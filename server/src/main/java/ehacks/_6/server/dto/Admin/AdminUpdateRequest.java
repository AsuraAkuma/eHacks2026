package ehacks._6.server.dto.Admin;

import ehacks._6.server.lib.AdminPermissions;

public class AdminUpdateRequest {
    private Long adminId;
    private Long userId;
    private String email;
    private AdminPermissions permissions; // stored as JSON string

    public AdminUpdateRequest() {
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public AdminPermissions getPermissions() {
        return permissions;
    }

    public void setPermissions(AdminPermissions permissions) {
        this.permissions = permissions;
    }
}
