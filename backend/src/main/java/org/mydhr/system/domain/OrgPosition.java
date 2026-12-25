package org.mydhr.system.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.mydhr.common.core.domain.TenantEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("org_position")
public class OrgPosition extends TenantEntity {
    private static final long serialVersionUID = 1L;

    @TableId
    private Long positionId;
    private Long deptId;
    private String positionCode;
    private String positionName;
    private String businessLine;
    private String importantPost;
    private String status;
}
