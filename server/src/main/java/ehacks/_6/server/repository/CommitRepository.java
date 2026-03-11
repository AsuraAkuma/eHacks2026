package ehacks._6.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ehacks._6.server.entity.Commit;

@Repository
public interface CommitRepository extends JpaRepository<Commit, Integer> {

}
