package ehacks._6.server.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ehacks._6.server.entity.JudgeQuestion;

@Repository
public interface JudgeQuestionRepository extends JpaRepository<JudgeQuestion, Long> {
    List<JudgeQuestion> findByProjectCategoryAndIsActiveTrueOrderByDisplayOrderAscIdAsc(String projectCategory);

    List<JudgeQuestion> findAllByOrderByProjectCategoryAscDisplayOrderAscIdAsc();

    boolean existsByProjectCategoryAndQuestionKeyAndIsActiveTrue(String projectCategory, String questionKey);
}
