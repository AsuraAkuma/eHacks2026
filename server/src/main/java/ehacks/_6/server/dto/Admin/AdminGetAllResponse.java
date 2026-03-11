package ehacks._6.server.dto.Admin;

import java.util.List;

import ehacks._6.server.entity.Admin;

public class AdminGetAllResponse {
    private List<Admin> admins;

    public AdminGetAllResponse() {
    }

    public List<Admin> getAdmins() {
        return admins;
    }

    public void setAdmins(List<Admin> admins) {
        this.admins = admins;
    }
}
