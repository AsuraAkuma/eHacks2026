package ehacks._6.server.entity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import ehacks._6.server.lib.AdminPermissions;
import ehacks._6.server.repository.AdminRoleRepository;
import jakarta.persistence.*;
import tools.jackson.databind.ObjectMapper;

@Entity
@Table(name = "admins")
public class Admin {
    @Column(name = "admin_id", nullable = false, unique = true)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long adminId;
    @Column(name = "email", nullable = false, unique = true)
    private String email;
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    @Column(name = "permissions", nullable = false, columnDefinition = "TEXT")
    private String permissions;
    @Column(name = "role_ids", nullable = true)
    private String roleIds;
    @Column(name = "username", nullable = true)
    private String username;
    @Column(name = "changed_password", nullable = false)
    private Boolean changedPassword;
    @Column(name = "password_reset_token", nullable = true)
    private String passwordResetToken;
    @Column(name = "token_expiry", nullable = true)
    private Timestamp tokenExpiry;
    @Column(name = "discord_id", nullable = false)
    private String discordId;

    @Autowired
    @Transient
    private AdminRoleRepository adminRoleRepository;

    public Admin() {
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

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getPermissions() {
        return this.permissions;
    }

    public void setPermissions(String permissions) {
        this.permissions = permissions;
    }

    public AdminPermissions getPermissionsObject() {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(this.permissions, AdminPermissions.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void setPermissionsObject(AdminPermissions permissions) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            this.permissions = mapper.writeValueAsString(permissions);
        } catch (Exception e) {
            e.printStackTrace();
            this.permissions = "{}";
        }
    }

    public List<Long> getRoleIds() {
        List<Long> roleIds = new ArrayList<Long>();
        if (this.roleIds == null || this.roleIds.isEmpty()) {
            return roleIds;
        }
        for (String roleId : this.roleIds.split(", ")) {
            roleIds.add(Long.parseLong(roleId));
        }
        return roleIds;
    }

    public void setRoleIds(List<Long> roleIds) {
        this.roleIds = roleIds.toString();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Boolean getChangedPassword() {
        return changedPassword;
    }

    public void setChangedPassword(Boolean changedPassword) {
        this.changedPassword = changedPassword;
    }

    public String getPasswordResetToken() {
        return passwordResetToken;
    }

    public void setPasswordResetToken(String passwordResetToken) {
        this.passwordResetToken = passwordResetToken;
    }

    public Timestamp getTokenExpiry() {
        return tokenExpiry;
    }

    public void setTokenExpiry(Timestamp tokenExpiry) {
        this.tokenExpiry = tokenExpiry;
    }

    public AdminPermissions getPermissionSummary() {
        // Get admin permissions
        AdminPermissions permissions = this.getPermissionsObject();
        // Get admin roles
        if (this.getRoleIds().isEmpty()) {
            return permissions;
        }
        List<AdminRole> roles = adminRoleRepository.findByRoleIdIn(this.getRoleIds());
        if (roles.isEmpty()) {
            return permissions;
        }
        // Go through each role and combine permissions
        for (AdminRole role : roles) {
            AdminPermissions rolePermissions = role.getPermissionsObject();
            permissions = permissions.combineRolePermissions(rolePermissions);
        }
        return permissions;
    }

    public void generatePasswordResetToken() {
        String token = java.util.UUID.randomUUID().toString();
        this.setPasswordResetToken(token);
        // Set token expiry to 1 hour from now
        Timestamp expiry = new Timestamp(System.currentTimeMillis() + 3600 * 1000);
        this.setTokenExpiry(expiry);
    }

    public String getDiscordId() {
        return discordId;
    }

    public void setDiscordId(String discordId) {
        this.discordId = discordId;
    }
}
