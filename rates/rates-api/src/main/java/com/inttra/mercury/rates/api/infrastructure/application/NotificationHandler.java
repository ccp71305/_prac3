package com.inttra.mercury.rates.api.infrastructure.application;

public interface NotificationHandler<NotificationT extends Notification> {
    void handle(NotificationT notification);
}
