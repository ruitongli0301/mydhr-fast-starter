package org.mydhr.system.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.mydhr.common.core.domain.TenantEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("org_person")
public class OrgPerson extends TenantEntity {
    private static final long serialVersionUID = 1L;

    @TableId
    private Long id;
    private String empNo;
    private String empName;
    private Long deptId;
    private String positionName;
    private String status;
}
