package org.mydhr.system.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.mydhr.common.core.domain.TenantEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("emp_assignment")
public class EmpAssignment extends TenantEntity {
    private static final long serialVersionUID = 1L;

    @TableId
    private Long assignmentId;
    private Long empId;
    private Long deptId;
    private Long positionId;
    private String assignmentKind;
    private String startDate;
    private String endDate;
    private String status;
}
