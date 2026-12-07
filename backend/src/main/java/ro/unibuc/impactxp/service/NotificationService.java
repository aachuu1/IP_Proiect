package ro.unibuc.impactxp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.dto.NotificationDto;
import ro.unibuc.impactxp.dto.NotificationsResponse;
import ro.unibuc.impactxp.model.Notification;
import ro.unibuc.impactxp.model.User;
import ro.unibuc.impactxp.repository.NotificationRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void send(User user, String type, String title, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        n.setRead(false);
        n.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(n);
    }

    public NotificationsResponse getNotifications(Integer userId) {
        List<NotificationDto> items = new ArrayList<>();
        for (Notification n : notificationRepository.findTop50ByUserIdOrderByCreatedAtDesc(userId)) {
            items.add(new NotificationDto(n.getId(), n.getType(), n.getTitle(), n.getMessage(), n.isRead(),
                    n.getCreatedAt()));
        }
        long unread = notificationRepository.countByUserIdAndReadFalse(userId);
        return new NotificationsResponse(unread, items);
    }

    @Transactional
    public void markAllRead(Integer userId) {
        for (Notification n : notificationRepository.findByUserIdAndReadFalse(userId)) {
            n.setRead(true);
        }
    }
}
