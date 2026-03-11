package ehacks._6.server.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ehacks._6.server.entity.JudgeSubmission;

@Repository
public interface JudgeSubmissionRepository extends JpaRepository<JudgeSubmission, Long> {
    Optional<JudgeSubmission> findByJudgeIdAndTeamId(Long judgeId, Long teamId);

    List<JudgeSubmission> findByJudgeIdAndIsDraftFalse(Long judgeId);

    List<JudgeSubmission> findByJudgeId(Long judgeId);

    List<JudgeSubmission> findByIsDraftFalse();

    List<JudgeSubmission> findByTeamIdAndIsDraftFalseOrderBySubmittedAtDesc(Long teamId);
}
