package ehacks._6.server.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import ehacks._6.server.entity.Team;

@Repository
public interface teamRepository extends JpaRepository<Team, Long> {
    public Optional<Team> findByInviteCode(String inviteCode);

    public int countByTotalPointsGreaterThan(int totalPoints);

    @Query("SELECT tm.team FROM TeamMember tm WHERE tm.userId = :userId")
    public Optional<Team> findByUserId(Long userId);

    public Optional<Team> findTopByOrderByTotalPointsDesc();

    // Return teams ordered by totalPoints descending. Mapping to TeamGetAllResponse
    // (including member lists) should be performed in the service/controller layer
    // because JPQL cannot easily construct DTOs with nested collections in one
    // query.
    public List<Team> findAllByOrderByTotalPointsDesc();

    public List<Team> findAllByOrderByRankAscIdAsc();
}
