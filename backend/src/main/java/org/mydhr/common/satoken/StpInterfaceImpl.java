package org.mydhr.common.satoken;

import cn.dev33.satoken.stp.StpInterface;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class StpInterfaceImpl implements StpInterface {

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        LoginUser user = LoginHelper.getLoginUser();
        if (user.getPermissions() == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(user.getPermissions());
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        LoginUser user = LoginHelper.getLoginUser();
        if (user.getRoleKeys() == null) {
            return Collections.emptyList();
        }
        return user.getRoleKeys();
    }
}
