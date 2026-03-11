package ehacks._6.server.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ehacks._6.server.dto.Team.TeamMemberResponse;
import ehacks._6.server.entity.TeamMember;
import jakarta.persistence.LockModeType;

@Repository
public interface teamMemberRepository extends JpaRepository<TeamMember, Long> {
    public TeamMember findByUserId(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT tm FROM TeamMember tm WHERE tm.userId = :userId")
    public TeamMember findByUserIdForUpdate(@Param("userId") Long userId);

    @Query("SELECT new ehacks._6.server.dto.Team.TeamMemberResponse(tm.userId, tm.team, tm.isCaptain, tm.isViceCaptain, tm.points, r.firstName, r.lastName, r.profilePictureUrl, tm.role, r.altColorForeground, r.altColorBackground, r.altProfilePictureUrl, r.altName, r.privacyPublicName, r.privacyPublicProfilePicture, r.checkedIn)"
            +
            " FROM TeamMember tm LEFT JOIN Registration r ON tm.userId = r.id WHERE tm.team.id = :teamId")
    public List<TeamMemberResponse> findByTeamId(@Param("teamId") Long teamId);

    @Query("SELECT COALESCE(SUM(tm.points), 0) FROM TeamMember tm WHERE tm.team.id = :teamId")
    public int sumOfPointsByTeamId(@Param("teamId") Long teamId);

    @Query("SELECT tm FROM TeamMember tm WHERE tm.team.id = :teamId")
    public List<TeamMember> findAllEntitiesByTeamId(@Param("teamId") Long teamId);

    public TeamMember findByTeamIdAndIsCaptainTrue(Long teamId);

    public TeamMember findByTeamIdAndIsViceCaptainTrue(Long teamId);

    public TeamMember findByTeamIdAndUserId(Long teamId, Long userId);
}
