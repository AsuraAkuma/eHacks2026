package ehacks._6.server.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import ehacks._6.server.entity.SiteNotification;

@Repository
public interface SiteNotificationRepository extends JpaRepository<SiteNotification, Long> {

    @Query("SELECT n FROM SiteNotification n WHERE n.isActive = true AND (n.startsAt IS NULL OR n.startsAt <= CURRENT_TIMESTAMP) AND (n.endsAt IS NULL OR n.endsAt >= CURRENT_TIMESTAMP) ORDER BY n.displayOrder ASC, n.createdAt DESC")
    List<SiteNotification> findActiveNotifications();
}