package org.mydhr.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.mydhr.system.domain.SysDept;

import java.util.List;

public interface SysDeptMapper extends BaseMapper<SysDept> {

    @Select("""
        SELECT dept_id FROM sys_dept
        WHERE tenant_id = #{tenantId} AND del_flag = '0'
          AND (dept_id = #{deptId} OR (',' || ancestors || ',') LIKE ('%,' || #{deptId} || ',%'))
        """)
    List<Long> selectChildDeptIds(@Param("tenantId") String tenantId, @Param("deptId") Long deptId);

    @Select("SELECT dept_id FROM sys_role_dept WHERE role_id = #{roleId}")
    List<Long> selectCustomDeptIds(@Param("roleId") Long roleId);
}
