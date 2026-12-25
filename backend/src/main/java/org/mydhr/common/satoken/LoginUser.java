package org.mydhr.common.satoken;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

@Data
public class LoginUser implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String tenantId;
    private String tenantName;
    private Long deptId;
    private String userName;
    private String nickName;
    private List<Long> roleIds;
    private List<String> roleKeys;
    private Set<String> permissions;
    /** 当前用户拥有数据权限的部门ID集合，null表示全部部门（仅超级管理员） */
    private Set<Long> authorizedDeptIds;
}
