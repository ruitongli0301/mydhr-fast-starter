package org.mydhr.common.core.domain;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

@Data
public class TableDataInfo<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private long total;
    private List<T> rows;
    private int code;
    private String msg;

    public TableDataInfo() {
    }

    public static <T> TableDataInfo<T> build(IPage<T> page) {
        TableDataInfo<T> rsp = new TableDataInfo<>();
        rsp.setCode(200);
        rsp.setMsg("查询成功");
        rsp.setRows(page.getRecords());
        rsp.setTotal(page.getTotal());
        return rsp;
    }

    public static <T> TableDataInfo<T> build(List<T> list, long total) {
        TableDataInfo<T> rsp = new TableDataInfo<>();
        rsp.setCode(200);
        rsp.setMsg("查询成功");
        rsp.setRows(list != null ? list : Collections.emptyList());
        rsp.setTotal(total);
        return rsp;
    }
}
