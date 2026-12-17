package com.example.cinema.api.gateway;

import com.example.cinema.api.dto.webhook.ExternalPaymentSnapshot;

public interface ExternalPaymentProvider {

    ExternalPaymentSnapshot getPayment(String providerPaymentId);
}
