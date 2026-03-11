package ehacks._6.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ehacks._6.server.entity.EventDetails;

@Repository
public interface EventDetailsRepository extends JpaRepository<EventDetails, Long> {

}
