package ehacks._6.server.lib;

import org.springframework.beans.factory.annotation.Autowired;

import ehacks._6.server.dto.BaseResponse;
import ehacks._6.server.entity.Admin;
import ehacks._6.server.repository.AdminRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class AdminVerify {
    @Autowired
    AdminRepository adminRepository;

    public BaseResponse checkForPermission(HttpServletRequest request, String permission) {

        HttpSession session = request.getSession(false);
        Admin currentAdmin = adminRepository.findById((Long) session.getAttribute("userId")).orElse(null);
        if (currentAdmin == null || !currentAdmin.getPermissionSummary().getPermission(permission)) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Insufficient permissions to " + permission);
            resp.setData(null);
            return resp;
        }
        BaseResponse resp = new BaseResponse();
        resp.setSuccess(true);
        resp.setMessage(null);
        resp.setData(null);
        return resp;
    }
}
