package ehacks._6.server.repository;

import ehacks._6.server.entity.ScheduleEvent;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ScheduleRepository extends JpaRepository<ScheduleEvent, Long> {

}
