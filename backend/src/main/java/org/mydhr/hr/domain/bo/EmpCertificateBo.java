package org.mydhr.hr.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.mydhr.common.core.validate.AddGroup;
import org.mydhr.common.core.validate.EditGroup;

@Data
public class EmpCertificateBo {

    @NotNull(message = "证书ID不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "持证员工不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long empId;

    @NotBlank(message = "证书名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String certName;

    @NotBlank(message = "证书类别不能为空", groups = {AddGroup.class, EditGroup.class})
    private String certType;

    @NotBlank(message = "证书编号不能为空", groups = {AddGroup.class})
    private String certNo;

    @NotBlank(message = "发证日期不能为空", groups = {AddGroup.class, EditGroup.class})
    private String issueDate;

    private String expireDate;

    @NotBlank(message = "证书状态不能为空", groups = {AddGroup.class, EditGroup.class})
    private String certStatus;

    private String remark;

    /** 查询筛选参数 */
    private Long deptId;
    private String keyword;
}
