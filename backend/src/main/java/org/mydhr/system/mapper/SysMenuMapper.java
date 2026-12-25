package org.mydhr.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.mydhr.system.domain.SysMenu;

import java.util.List;

public interface SysMenuMapper extends BaseMapper<SysMenu> {

    @Select("""
        SELECT DISTINCT m.* FROM sys_menu m
        JOIN sys_role_menu rm ON rm.menu_id = m.menu_id
        JOIN sys_user_role ur ON ur.role_id = rm.role_id
        WHERE ur.user_id = #{userId} AND m.status = '0' AND m.menu_type IN ('M', 'C')
        ORDER BY m.parent_id, m.order_num
        """)
    List<SysMenu> selectMenuTreeByUserId(@Param("userId") Long userId);
}
