package com.bibliotech.notification.service;

import com.bibliotech.notification.dto.NotificationRequest;
import com.bibliotech.notification.dto.NotificationResponse;
import com.bibliotech.notification.entity.Notification;
import com.bibliotech.notification.exception.NotFoundException;
import com.bibliotech.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public NotificationResponse send(NotificationRequest request) {
        Notification notification = new Notification(request.userId(), request.type(), request.message());
        Notification saved = repository.save(notification);
        // Console notification (database + console approach as specified)
        log.info("NOTIFICATION [{}] -> User: {} | Message: {}",
                saved.getType(), saved.getUserId(), saved.getMessage());
        return NotificationResponse.from(saved);
    }

    public List<NotificationResponse> getByUserId(String userId) {
        return repository.findByUserId(userId).stream()
                .map(NotificationResponse::from)
                .toList();
    }

    public NotificationResponse getById(Long id) {
        return repository.findById(id)
                .map(NotificationResponse::from)
                .orElseThrow(() -> new NotFoundException("Notification not found with id: " + id));
    }

    public List<NotificationResponse> getAll() {
        return repository.findAll().stream()
                .map(NotificationResponse::from)
                .toList();
    }
}
