package org.mydhr.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.mydhr.system.domain.SysRole;
import org.mydhr.system.domain.SysUser;

import java.util.List;

public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("""
        SELECT r.* FROM sys_role r
        JOIN sys_user_role ur ON ur.role_id = r.role_id
        WHERE ur.user_id = #{userId} AND r.status = '0' AND r.del_flag = '0'
        """)
    List<SysRole> selectRolesByUserId(@Param("userId") Long userId);

    @Select("""
        SELECT DISTINCT m.perms FROM sys_menu m
        JOIN sys_role_menu rm ON rm.menu_id = m.menu_id
        JOIN sys_user_role ur ON ur.role_id = rm.role_id
        WHERE ur.user_id = #{userId} AND m.status = '0' AND m.perms IS NOT NULL AND m.perms != ''
        """)
    List<String> selectPermsByUserId(@Param("userId") Long userId);

    @Select("SELECT tenant_name FROM sys_tenant WHERE tenant_id = #{tenantId} AND status = '0' LIMIT 1")
    String selectTenantName(@Param("tenantId") String tenantId);
}
