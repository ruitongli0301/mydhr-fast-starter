package org.mydhr.system.controller;

import cn.dev33.satoken.stp.StpUtil;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.mydhr.common.core.domain.R;
import org.mydhr.common.satoken.LoginHelper;
import org.mydhr.system.service.SysAuthService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysAuthService authService;

    @PostMapping("/login")
    public R<Map<String, Object>> login(@Validated @RequestBody LoginBody body) {
        return R.ok(authService.login(body.getUsername(), body.getPassword()));
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        if (StpUtil.isLogin()) {
            StpUtil.logout();
        }
        return R.ok();
    }

    @GetMapping("/userInfo")
    public R<Map<String, Object>> userInfo() {
        return R.ok(authService.buildUserInfo(LoginHelper.getLoginUser()));
    }

    @Data
    public static class LoginBody {
        @NotBlank(message = "用户名不能为空")
        private String username;
        @NotBlank(message = "密码不能为空")
        private String password;
    }
}
