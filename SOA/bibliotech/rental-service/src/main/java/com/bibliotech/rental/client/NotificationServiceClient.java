package com.bibliotech.rental.client;

import com.bibliotech.rental.dto.NotificationRequest;
import com.bibliotech.rental.dto.NotificationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service")
public interface NotificationServiceClient {

    @PostMapping("/notifications")
    NotificationResponse sendNotification(@RequestBody NotificationRequest request);
}
