package ehacks._6.server.entity;

import ehacks._6.server.lib.AdminPermissions;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import tools.jackson.databind.ObjectMapper;

@Entity
@Table(name = "admin_roles")
public class AdminRole {
    @Column(name = "role_id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roleId;
    @Column(name = "role_name", nullable = false, unique = true)
    private String roleName;
    @Column(name = "description", nullable = false, length = 1000)
    private String description;
    @Column(name = "permissions", nullable = false, columnDefinition = "TEXT")
    private String permissions;
    @Column(name = "position", nullable = true)
    private Integer position;

    public AdminRole() {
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPermissions() {
        return permissions;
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

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }
}
