package ehacks._6.server.dto.Admin.Role;

import ehacks._6.server.lib.AdminPermissions;

public class AdminRoleCreateRequest {
    private String roleName;
    private AdminPermissions permissions; // stored as JSON string

    public AdminRoleCreateRequest(String roleName, AdminPermissions permissions) {
        this.roleName = roleName;
        this.permissions = permissions;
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
