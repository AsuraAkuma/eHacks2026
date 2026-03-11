package ehacks._6.server.dto.Admin;

import ehacks._6.server.lib.AdminPermissions;

public class AdminCreateRequest {
    private Long adminId;
    private String email;
    private String password;
    private AdminPermissions permissions; // stored as JSON string

    public AdminCreateRequest() {
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public AdminPermissions getPermissions() {
        return permissions;
    }

    public void setPermissions(AdminPermissions permissions) {
        this.permissions = permissions;
    }
}