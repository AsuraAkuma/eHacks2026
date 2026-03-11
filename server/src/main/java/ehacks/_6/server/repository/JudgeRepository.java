package ehacks._6.server.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ehacks._6.server.entity.Judge;

@Repository
public interface JudgeRepository extends JpaRepository<Judge, Long> {
    Optional<Judge> findByLoginCodeAndIsActiveTrue(String loginCode);

    boolean existsByLoginCode(String loginCode);

    boolean existsByEmailIgnoreCase(String email);

    List<Judge> findAllByOrderByCreatedAtDesc();
}
