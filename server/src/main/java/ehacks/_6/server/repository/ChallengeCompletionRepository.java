package ehacks._6.server.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ehacks._6.server.dto.Challenge.ChallengeCompletionResponse;
import ehacks._6.server.entity.ChallengeCompletion;

@Repository
public interface ChallengeCompletionRepository extends JpaRepository<ChallengeCompletion, Long> {
    public ChallengeCompletion findById(long id);

    @Query("SELECT new ehacks._6.server.dto.Challenge.ChallengeCompletionResponse(cc.id, c.id, c.name, c.points, cc.completionTime, c.description) "
            + "FROM ChallengeCompletion cc LEFT JOIN cc.challenge c WHERE cc.user.id = :userId")
    public List<ChallengeCompletionResponse> findAllByUser_Id(@Param("userId") Long userId);

    // Find challenge completions for all users on a team by resolving member user
    // IDs
    // from TeamMember. Grouping by challenge ensures one entry per unique
    // challenge.
    @Query("SELECT new ehacks._6.server.dto.Challenge.ChallengeCompletionResponse(MIN(cc.id), c.id, c.name, c.points, MIN(cc.completionTime), c.description) "
            + "FROM ChallengeCompletion cc LEFT JOIN cc.challenge c "
            + "WHERE cc.user.id IN (SELECT tm.userId FROM TeamMember tm WHERE tm.team.id = :teamId) "
            + "GROUP BY c.id, c.name, c.points, c.description")
    public List<ChallengeCompletionResponse> findAllByTeam_Id(@Param("teamId") Long teamId);
}
