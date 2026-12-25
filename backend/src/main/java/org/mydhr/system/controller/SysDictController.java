package org.mydhr.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.mydhr.common.core.domain.R;
import org.mydhr.common.satoken.LoginHelper;
import org.mydhr.system.domain.SysDictData;
import org.mydhr.system.mapper.SysDictDataMapper;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/dict")
@RequiredArgsConstructor
public class SysDictController {

    private final SysDictDataMapper dictDataMapper;

    @PostMapping("/batch")
    public R<Map<String, List<SysDictData>>> batch(@RequestBody List<String> dictTypes) {
        Map<String, List<SysDictData>> result = new LinkedHashMap<>();
        if (dictTypes == null || dictTypes.isEmpty()) {
            return R.ok(result);
        }
        String tenantId = LoginHelper.getTenantId();
        for (String type : dictTypes) {
            List<SysDictData> items = dictDataMapper.selectList(new LambdaQueryWrapper<SysDictData>()
                .eq(SysDictData::getTenantId, tenantId)
                .eq(SysDictData::getDictType, type)
                .eq(SysDictData::getStatus, "0")
                .orderByAsc(SysDictData::getDictSort));
            result.put(type, items);
        }
        return R.ok(result);
    }
}
