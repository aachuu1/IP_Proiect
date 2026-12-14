package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unibuc.impactxp.model.Notification;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {

    List<Notification> findTop50ByUserIdOrderByCreatedAtDesc(Integer userId);

    List<Notification> findByUserIdAndReadFalse(Integer userId);

    long countByUserIdAndReadFalse(Integer userId);
}
