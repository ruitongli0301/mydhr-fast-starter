package org.mydhr.system.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.mydhr.common.core.exception.ServiceException;
import org.mydhr.common.satoken.LoginHelper;
import org.mydhr.common.satoken.LoginUser;
import org.mydhr.system.domain.SysRole;
import org.mydhr.system.domain.SysUser;
import org.mydhr.system.mapper.SysDeptMapper;
import org.mydhr.system.mapper.SysFieldMapper;
import org.mydhr.system.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SysAuthService {

    private final SysUserMapper userMapper;
    private final SysDeptMapper deptMapper;
    private final SysFieldMapper fieldMapper;

    public Map<String, Object> login(String username, String password) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getUserName, username)
            .eq(SysUser::getDelFlag, "0")
            .last("LIMIT 1"));
        if (user == null || !Objects.equals(user.getPassword(), password)) {
            throw new ServiceException(400, "用户名或密码错误");
        }
        if (!"0".equals(user.getStatus())) {
            throw new ServiceException(403, "账号已被停用");
        }

        List<SysRole> roles = userMapper.selectRolesByUserId(user.getUserId());
        if (roles.isEmpty()) {
            throw new ServiceException(403, "用户未分配有效角色");
        }
        List<String> perms = userMapper.selectPermsByUserId(user.getUserId());

        Set<Long> authorizedDeptIds = resolveDataScope(user.getTenantId(), user.getDeptId(), roles);

        String tenantName = userMapper.selectTenantName(user.getTenantId());

        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getUserId());
        loginUser.setTenantId(user.getTenantId());
        loginUser.setTenantName(tenantName != null ? tenantName : "亚派家人");
        loginUser.setDeptId(user.getDeptId());
        loginUser.setUserName(user.getUserName());
        loginUser.setNickName(user.getNickName());
        loginUser.setRoleIds(roles.stream().map(SysRole::getRoleId).toList());
        loginUser.setRoleKeys(roles.stream().map(SysRole::getRoleKey).toList());
        loginUser.setPermissions(new HashSet<>(perms));
        loginUser.setAuthorizedDeptIds(authorizedDeptIds);

        LoginHelper.login(loginUser);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("access_token", StpUtil.getTokenValue());
        res.put("user", buildUserInfo(loginUser));
        return res;
    }

    public Map<String, Object> buildUserInfo(LoginUser loginUser) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("userId", loginUser.getUserId());
        info.put("tenantId", loginUser.getTenantId());
        info.put("tenantName", loginUser.getTenantName());
        info.put("deptId", loginUser.getDeptId());
        info.put("userName", loginUser.getUserName());
        info.put("nickName", loginUser.getNickName());
        info.put("roles", loginUser.getRoleKeys());
        info.put("permissions", loginUser.getPermissions());
        info.put("authorizedDeptIds", loginUser.getAuthorizedDeptIds());
        return info;
    }

    /**
     * 解析角色数据权限范围：null 表示全部门，非 null 表示受限部门 ID 集合。
     */
    private Set<Long> resolveDataScope(String tenantId, Long userDeptId, List<SysRole> roles) {
        Set<Long> deptIds = new HashSet<>();
        for (SysRole role : roles) {
            String ds = role.getDataScope();
            if ("1".equals(ds)) {
                return null; // 全部数据权限
            } else if ("2".equals(ds)) {
                deptIds.addAll(deptMapper.selectCustomDeptIds(role.getRoleId()));
            } else if ("3".equals(ds)) {
                deptIds.add(userDeptId);
            } else if ("4".equals(ds)) {
                deptIds.addAll(deptMapper.selectChildDeptIds(tenantId, userDeptId));
            }
        }
        return deptIds;
    }

    /**
     * 合并多角色字段权限（Fail-Closed：未配置角色策略时默认 0 隐藏；多角色取最小权限，0 < 3 < 2 < 1）。
     */
    public Map<String, List<Map<String, Object>>> getFieldBatch(List<String> entityCodes) {
        LoginUser user = LoginHelper.getLoginUser();
        Map<String, List<Map<String, Object>>> result = new LinkedHashMap<>();
        if (entityCodes == null || entityCodes.isEmpty()) {
            return result;
        }
        for (String entityCode : entityCodes) {
            Map<String, Map<String, Object>> merged = new LinkedHashMap<>();
            for (Long roleId : user.getRoleIds()) {
                List<Map<String, Object>> rows = fieldMapper.selectFieldsByEntityAndRole(
                    user.getTenantId(), entityCode, roleId);
                for (Map<String, Object> row : rows) {
                    String prop = String.valueOf(row.get("prop_name"));
                    int perm = row.get("form_column_type") == null ? 0
                        : ((Number) row.get("form_column_type")).intValue();
                    if (!merged.containsKey(prop)) {
                        Map<String, Object> item = new LinkedHashMap<>();
                        item.put("fieldTablename", row.get("field_tablename"));
                        item.put("fieldChinaName", row.get("field_china_name"));
                        item.put("propName", prop);
                        item.put("controlType", row.get("control_type"));
                        item.put("dictCode", row.get("dict_code"));
                        item.put("fieldIsNull", row.get("field_is_null"));
                        item.put("encrypted", row.get("encrypted"));
                        item.put("labelZh", row.get("label_zh"));
                        item.put("labelEn", row.get("label_en"));
                        item.put("formColumnType", perm);
                        merged.put(prop, item);
                    } else {
                        int existing = ((Number) merged.get(prop).get("formColumnType")).intValue();
                        merged.get(prop).put("formColumnType", stricterPerm(existing, perm));
                    }
                }
            }
            result.put(entityCode, new ArrayList<>(merged.values()));
        }
        return result;
    }

    /** 权限严格度排序：0(隐藏) < 3(脱敏只读) < 2(只读) < 1(读写) */
    private int stricterPerm(int a, int b) {
        return rank(a) <= rank(b) ? a : b;
    }

    private int rank(int perm) {
        return switch (perm) {
            case 0 -> 0;
            case 3 -> 1;
            case 2 -> 2;
            case 1 -> 3;
            default -> 0;
        };
    }
}
