package ro.unibuc.impactxp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.domain.Notification;
import ro.unibuc.impactxp.domain.User;
import ro.unibuc.impactxp.repository.NotificationRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** Notificari in aplicatie (ecranul A12): XP primit, level-up, insigne noi, starea contului. */
@Service
public class NotificationService {

    public record NotificationDto(Integer id, String type, String title, String message, boolean read,
                                  LocalDateTime createdAt) {
    }

    public record NotificationList(long unread, List<NotificationDto> items) {
    }

    private final NotificationRepository repository;
    private final Clock clock;

    public NotificationService(NotificationRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public void notify(User user, String type, String title, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        n.setRead(false);
        n.setCreatedAt(LocalDateTime.now(clock));
        repository.save(n);
    }

    @Transactional(readOnly = true)
    public NotificationList list(Integer userId) {
        List<NotificationDto> items = repository.findTop50ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(n -> new NotificationDto(n.getId(), n.getType(), n.getTitle(), n.getMessage(), n.isRead(),
                        n.getCreatedAt()))
                .toList();
        return new NotificationList(repository.countByUserIdAndReadFalse(userId), items);
    }

    @Transactional
    public void markAllRead(Integer userId) {
        repository.markAllRead(userId);
    }
}
