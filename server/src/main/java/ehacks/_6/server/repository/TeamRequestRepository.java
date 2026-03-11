package ehacks._6.server.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import ehacks._6.server.dto.Team.TeamJoinRequestsResponse;
import ehacks._6.server.entity.TeamRequest;

@Repository
public interface TeamRequestRepository extends JpaRepository<TeamRequest, Long> {
    public TeamRequest findByUserIdAndTeamId(Long userId, Long teamId);

    public TeamRequest findByUserIdAndTeamIdAndStatus(Long userId, Long teamId, String status);

    public List<TeamRequest> findByUserIdAndStatus(Long userId, String status);

    public void deleteByUserIdAndTeamId(Long userId, Long teamId);

    public void deleteByUserId(Long userId);

    public void deleteByUserIdAndStatus(Long userId, String status);

    @Query("SELECT new ehacks._6.server.dto.Team.TeamJoinRequestsResponse(tr.id, tr.userId, tr.teamId, tr.expiryTimestamp, tr.status, r.firstName, r.lastName, r.profilePictureUrl) FROM TeamRequest tr LEFT JOIN Registration r ON tr.userId = r.id WHERE tr.teamId = ?1 AND tr.status = ?2")
    public List<TeamJoinRequestsResponse> findByTeamIdAndStatus(Long teamId, String status);
}
