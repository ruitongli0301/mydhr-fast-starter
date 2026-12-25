package org.mydhr.common.satoken;

import cn.dev33.satoken.stp.StpUtil;
import org.mydhr.common.core.exception.ServiceException;

public class LoginHelper {

    public static final String LOGIN_USER_KEY = "loginUser";

    public static void login(LoginUser loginUser) {
        StpUtil.login(loginUser.getUserId());
        StpUtil.getSession().set(LOGIN_USER_KEY, loginUser);
    }

    public static LoginUser getLoginUser() {
        if (!StpUtil.isLogin()) {
            throw new ServiceException(401, "未登录");
        }
        LoginUser user = (LoginUser) StpUtil.getSession().get(LOGIN_USER_KEY);
        if (user == null) {
            throw new ServiceException(401, "会话上下文缺失");
        }
        return user;
    }

    public static Long getUserId() {
        return getLoginUser().getUserId();
    }

    public static String getTenantId() {
        return getLoginUser().getTenantId();
    }

    public static Long getDeptId() {
        return getLoginUser().getDeptId();
    }
}
