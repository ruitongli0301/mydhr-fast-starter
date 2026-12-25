package org.mydhr.system.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("sys_dict_data")
public class SysDictData implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId
    private Long dictCode;
    private String tenantId;
    private Integer dictSort;
    private String dictLabel;
    private String dictValue;
    private String dictType;
    private String listClass;
    private String status;
}
