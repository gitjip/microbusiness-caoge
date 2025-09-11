package com.microbusiness.model;

/**
 * 用户角色枚举
 */
public enum UserRole {
    USER("普通用户", "USER"),
    MANAGER("管理员", "MANAGER"), 
    ADMIN("超级管理员", "ADMIN");
    
    private final String displayName;
    private final String roleName;
    
    UserRole(String displayName, String roleName) {
        this.displayName = displayName;
        this.roleName = roleName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getRoleName() {
        return roleName;
    }
    
    /**
     * 根据角色名称获取角色枚举
     * @param roleName 角色名称
     * @return UserRole
     */
    public static UserRole fromRoleName(String roleName) {
        for (UserRole role : values()) {
            if (role.getRoleName().equals(roleName)) {
                return role;
            }
        }
        return USER; // 默认返回普通用户
    }
    
    /**
     * 检查是否为管理员角色
     * @return true if role is ADMIN or MANAGER
     */
    public boolean isAdminRole() {
        return this == ADMIN || this == MANAGER;
    }
}
