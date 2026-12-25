package org.mydhr.hr.domain.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class EmpCertificateVo implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long empId;
    private String empNo;
    private String empName;
    private Long deptId;
    private String deptName;
    private String certName;
    private String certType;
    private String certNo;
    private String issueDate;
    private String expireDate;
    private String certStatus;
    private String remark;
}
