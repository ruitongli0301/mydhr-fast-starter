package org.mydhr.system.controller;

import lombok.RequiredArgsConstructor;
import org.mydhr.common.core.domain.R;
import org.mydhr.common.satoken.LoginHelper;
import org.mydhr.system.domain.SysMenu;
import org.mydhr.system.mapper.SysMenuMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuMapper menuMapper;

    @GetMapping("/getRouters")
    public R<List<Map<String, Object>>> getRouters() {
        List<SysMenu> menus = menuMapper.selectMenuTreeByUserId(LoginHelper.getUserId());
        return R.ok(buildTree(menus, 0L));
    }

    private List<Map<String, Object>> buildTree(List<SysMenu> menus, Long parentId) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (SysMenu m : menus) {
            if (parentId.equals(m.getParentId())) {
                Map<String, Object> node = new LinkedHashMap<>();
                node.put("menuId", m.getMenuId());
                node.put("name", m.getMenuName());
                node.put("path", m.getPath());
                node.put("component", m.getComponent());
                node.put("icon", m.getIcon());
                node.put("perms", m.getPerms());
                List<Map<String, Object>> children = buildTree(menus, m.getMenuId());
                if (!children.isEmpty()) {
                    node.put("children", children);
                }
                list.add(node);
            }
        }
        return list;
    }
}
