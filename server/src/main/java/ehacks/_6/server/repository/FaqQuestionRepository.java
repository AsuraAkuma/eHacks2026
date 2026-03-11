package ehacks._6.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ehacks._6.server.entity.FaqQuestion;

@Repository
public interface FaqQuestionRepository extends JpaRepository<FaqQuestion, Long> {

}
