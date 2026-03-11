package ehacks._6.server.dto.Admin.Role;

import ehacks._6.server.lib.AdminPermissions;

public class AdminRoleUpdateRequest {
    private Long roleId;
    private String roleName;
    private AdminPermissions permissions; // stored as JSON string

    public AdminRoleUpdateRequest() {
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public AdminPermissions getPermissions() {
        return permissions;
    }

    public void setPermissions(AdminPermissions permissions) {
        this.permissions = permissions;
    }
}
