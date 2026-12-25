package org.mydhr.system.controller;

import lombok.RequiredArgsConstructor;
import org.mydhr.common.core.domain.R;
import org.mydhr.system.service.SysAuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/field")
@RequiredArgsConstructor
public class SysFieldController {

    private final SysAuthService authService;

    @PostMapping("/batch")
    public R<Map<String, List<Map<String, Object>>>> batch(@RequestBody List<String> entityCodes) {
        return R.ok(authService.getFieldBatch(entityCodes));
    }
}
