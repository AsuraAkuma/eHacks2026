package ehacks._6.server.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ehacks._6.server.entity.AdminRole;

@Repository
public interface AdminRoleRepository extends JpaRepository<AdminRole, Long> {
    AdminRole findByRoleName(String roleName);

    AdminRole findByRoleId(Long roleId);

    List<AdminRole> findByRoleIdIn(List<Long> roleIds);
}
