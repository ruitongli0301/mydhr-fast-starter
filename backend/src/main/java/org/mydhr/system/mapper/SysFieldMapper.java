package org.mydhr.system.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface SysFieldMapper {

    @Select("""
        SELECT e.entity_code, f.field_id, f.field_tablename, f.field_china_name, f.prop_name,
               f.control_type, f.dict_code, f.field_is_null, f.encrypted, f.sort_order,
               COALESCE(i_zh.label, f.field_china_name) AS label_zh,
               COALESCE(i_en.label, f.prop_name) AS label_en,
               fr.form_column_type
        FROM sys_entity e
        JOIN sys_field f ON f.entity_id = e.entity_id AND f.tenant_id = e.tenant_id
        LEFT JOIN field_i18n i_zh ON i_zh.field_id = f.field_id AND i_zh.lang = 'zh_CN'
        LEFT JOIN field_i18n i_en ON i_en.field_id = f.field_id AND i_en.lang = 'en_US'
        LEFT JOIN sys_field_role fr ON fr.entity_id = e.entity_id AND fr.field_id = f.field_id AND fr.role_id = #{roleId}
        WHERE e.tenant_id = #{tenantId} AND e.entity_code = #{entityCode}
        ORDER BY f.sort_order ASC
        """)
    List<Map<String, Object>> selectFieldsByEntityAndRole(
        @Param("tenantId") String tenantId,
        @Param("entityCode") String entityCode,
        @Param("roleId") Long roleId
    );
}
