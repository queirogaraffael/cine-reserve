package com.example.cinema.api.gateway;

public interface WebhookGateway {
    void processWebhook(String notificationJson);
}
