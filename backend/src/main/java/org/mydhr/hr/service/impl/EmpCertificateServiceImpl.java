package org.mydhr.hr.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.mydhr.common.core.domain.PageQuery;
import org.mydhr.common.core.domain.TableDataInfo;
import org.mydhr.common.core.exception.ServiceException;
import org.mydhr.common.satoken.LoginHelper;
import org.mydhr.common.satoken.LoginUser;
import org.mydhr.hr.domain.EmpCertificate;
import org.mydhr.hr.domain.bo.EmpCertificateBo;
import org.mydhr.hr.domain.vo.EmpCertificateVo;
import org.mydhr.hr.mapper.EmpCertificateMapper;
import org.mydhr.hr.service.IEmpCertificateService;
import org.mydhr.system.domain.OrgPerson;
import org.mydhr.system.domain.SysDept;
import org.mydhr.system.mapper.OrgPersonMapper;
import org.mydhr.system.mapper.SysDeptMapper;
import org.mydhr.system.service.SysAuthService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmpCertificateServiceImpl implements IEmpCertificateService {

    private static final String ENTITY_CODE = "emp_certificate";

    private final EmpCertificateMapper certificateMapper;
    private final OrgPersonMapper personMapper;
    private final SysDeptMapper deptMapper;
    private final SysAuthService authService;

    @Override
    public TableDataInfo<EmpCertificateVo> queryPageList(EmpCertificateBo bo, PageQuery pageQuery) {
        LoginUser user = LoginHelper.getLoginUser();
        Set<Long> scope = user.getAuthorizedDeptIds();
        if (scope != null && scope.isEmpty()) {
            return TableDataInfo.build(Collections.emptyList(), 0);
        }

        LambdaQueryWrapper<EmpCertificate> qw = new LambdaQueryWrapper<EmpCertificate>()
            .eq(EmpCertificate::getTenantId, user.getTenantId());

        // 1. 组织数据权限过滤（前端筛选只能缩小范围，绝不能扩权）
        if (scope != null) {
            if (bo.getDeptId() != null && !scope.contains(bo.getDeptId())) {
                return TableDataInfo.build(Collections.emptyList(), 0);
            }
            qw.in(EmpCertificate::getDeptId, scope);
        }
        if (bo.getDeptId() != null) {
            qw.eq(EmpCertificate::getDeptId, bo.getDeptId());
        }
        if (StrUtil.isNotBlank(bo.getCertType())) {
            qw.eq(EmpCertificate::getCertType, bo.getCertType());
        }
        if (StrUtil.isNotBlank(bo.getCertStatus())) {
            qw.eq(EmpCertificate::getCertStatus, bo.getCertStatus());
        }
        if (StrUtil.isNotBlank(bo.getKeyword())) {
            qw.like(EmpCertificate::getCertName, bo.getKeyword().trim());
        }
        qw.orderByDesc(EmpCertificate::getId);

        Page<EmpCertificate> page = certificateMapper.selectPage(pageQuery.build(), qw);
        if (page.getRecords().isEmpty()) {
            return TableDataInfo.build(Collections.emptyList(), 0);
        }

        // 2. 批量补齐员工与组织显示名
        Set<Long> empIds = page.getRecords().stream().map(EmpCertificate::getEmpId).collect(Collectors.toSet());
        Set<Long> deptIds = page.getRecords().stream().map(EmpCertificate::getDeptId).collect(Collectors.toSet());
        Map<Long, OrgPerson> empMap = personMapper.selectBatchIds(empIds).stream()
            .collect(Collectors.toMap(OrgPerson::getId, p -> p));
        Map<Long, SysDept> deptMap = deptMapper.selectBatchIds(deptIds).stream()
            .collect(Collectors.toMap(SysDept::getDeptId, d -> d));

        // 3. 服务端字段级权限裁剪与脱敏
        Map<String, Integer> fieldPerms = getFieldPermMap();

        List<EmpCertificateVo> vos = page.getRecords().stream().map(entity -> {
            EmpCertificateVo vo = BeanUtil.copyProperties(entity, EmpCertificateVo.class);
            OrgPerson person = empMap.get(entity.getEmpId());
            if (person != null) {
                vo.setEmpNo(person.getEmpNo());
                vo.setEmpName(person.getEmpName());
            }
            SysDept dept = deptMap.get(entity.getDeptId());
            if (dept != null) {
                vo.setDeptName(dept.getDeptName());
            }
            applyFieldMask(vo, fieldPerms);
            return vo;
        }).toList();

        return TableDataInfo.build(vos, page.getTotal());
    }

    @Override
    public EmpCertificateVo queryById(Long id) {
        LoginUser user = LoginHelper.getLoginUser();
        EmpCertificate entity = certificateMapper.selectById(id);
        if (entity == null || !Objects.equals(entity.getTenantId(), user.getTenantId())) {
            throw new ServiceException(404, "证书记录不存在");
        }
        assertDeptInScope(user, entity.getDeptId());

        EmpCertificateVo vo = BeanUtil.copyProperties(entity, EmpCertificateVo.class);
        OrgPerson person = personMapper.selectById(entity.getEmpId());
        if (person != null) {
            vo.setEmpNo(person.getEmpNo());
            vo.setEmpName(person.getEmpName());
        }
        SysDept dept = deptMapper.selectById(entity.getDeptId());
        if (dept != null) {
            vo.setDeptName(dept.getDeptName());
        }
        applyFieldMask(vo, getFieldPermMap());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long insertByBo(EmpCertificateBo bo) {
        LoginUser user = LoginHelper.getLoginUser();
        OrgPerson person = personMapper.selectById(bo.getEmpId());
        if (person == null || !Objects.equals(person.getTenantId(), user.getTenantId())) {
            throw new ServiceException(400, "所选员工不存在");
        }
        assertDeptInScope(user, person.getDeptId());

        EmpCertificate entity = BeanUtil.copyProperties(bo, EmpCertificate.class);
        entity.setTenantId(user.getTenantId());
        entity.setDeptId(person.getDeptId());
        certificateMapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateByBo(EmpCertificateBo bo) {
        LoginUser user = LoginHelper.getLoginUser();
        EmpCertificate existing = certificateMapper.selectById(bo.getId());
        if (existing == null || !Objects.equals(existing.getTenantId(), user.getTenantId())) {
            throw new ServiceException(404, "证书记录不存在");
        }
        assertDeptInScope(user, existing.getDeptId());

        OrgPerson person = personMapper.selectById(bo.getEmpId());
        if (person == null || !Objects.equals(person.getTenantId(), user.getTenantId())) {
            throw new ServiceException(400, "所选员工不存在");
        }
        assertDeptInScope(user, person.getDeptId());

        Map<String, Integer> fieldPerms = getFieldPermMap();
        EmpCertificate update = BeanUtil.copyProperties(bo, EmpCertificate.class);
        update.setDeptId(person.getDeptId());
        // 不可写字段禁止通过接口覆盖原值（防只读/脱敏字段篡改）
        if (fieldPerms.getOrDefault("certNo", 0) != 1) {
            update.setCertNo(existing.getCertNo());
        }
        if (fieldPerms.getOrDefault("remark", 0) != 1) {
            update.setRemark(existing.getRemark());
        }
        certificateMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteWithValidByIds(List<Long> ids) {
        LoginUser user = LoginHelper.getLoginUser();
        List<EmpCertificate> records = certificateMapper.selectBatchIds(ids);
        if (records.size() != ids.size()) {
            throw new ServiceException(404, "部分记录不存在或已删除");
        }
        for (EmpCertificate r : records) {
            if (!Objects.equals(r.getTenantId(), user.getTenantId())) {
                throw new ServiceException(403, "跨租户越权操作");
            }
            assertDeptInScope(user, r.getDeptId());
        }
        certificateMapper.deleteBatchIds(ids);
    }

    private void assertDeptInScope(LoginUser user, Long deptId) {
        Set<Long> scope = user.getAuthorizedDeptIds();
        if (scope != null && !scope.contains(deptId)) {
            throw new ServiceException(403, "无权访问该机构下的员工数据");
        }
    }

    private Map<String, Integer> getFieldPermMap() {
        List<Map<String, Object>> fields = authService.getFieldBatch(List.of(ENTITY_CODE))
            .getOrDefault(ENTITY_CODE, Collections.emptyList());
        Map<String, Integer> map = new HashMap<>();
        for (Map<String, Object> f : fields) {
            map.put(String.valueOf(f.get("propName")), ((Number) f.get("formColumnType")).intValue());
        }
        return map;
    }

    /** 0=隐藏(置null), 3=脱敏只读(前4后2保留其余****) */
    private void applyFieldMask(EmpCertificateVo vo, Map<String, Integer> perms) {
        int certNoPerm = perms.getOrDefault("certNo", 0);
        if (certNoPerm == 0) {
            vo.setCertNo(null);
        } else if (certNoPerm == 3 && StrUtil.isNotBlank(vo.getCertNo())) {
            String raw = vo.getCertNo();
            vo.setCertNo(raw.length() <= 6 ? "****" : raw.substring(0, 4) + "****" + raw.substring(raw.length() - 2));
        }
        if (perms.getOrDefault("remark", 0) == 0) {
            vo.setRemark(null);
        }
    }
}
