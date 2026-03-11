package ehacks._6.server.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ehacks._6.server.entity.Registration;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    boolean existsByEmail(String email);

    Optional<Registration> findByEmail(String email);

    Optional<Registration> findByAltName(String altName);

    // Find all registrations that need transportation
    Iterable<Registration> findByNeedsTransportTrue();
}
