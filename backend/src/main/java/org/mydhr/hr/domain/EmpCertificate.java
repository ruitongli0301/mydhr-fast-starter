package org.mydhr.hr.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.mydhr.common.core.domain.TenantEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("emp_certificate")
public class EmpCertificate extends TenantEntity {
    private static final long serialVersionUID = 1L;

    @TableId
    private Long id;
    private Long empId;
    private Long deptId;
    private String certName;
    private String certType;
    private String certNo;
    private String issueDate;
    private String expireDate;
    private String certStatus;
    private String remark;
}
