package com.example.cinema.api.gateway;

import com.example.cinema.api.dto.email.EmailVerificationNotificationData;
import com.example.cinema.api.dto.email.PaymentCardInitiatedNotificationData;
import com.example.cinema.api.dto.email.PurchaseCreatedNotificationData;
import com.example.cinema.api.dto.email.UserCreatedNotificationData;

public interface EmailGateway {
    void sendWelcomeEmailComVerificacao(UserCreatedNotificationData dto);

    void sendEmailVerificacao(EmailVerificationNotificationData dto);

    void notifyPurchaseCreatedEmail(PurchaseCreatedNotificationData dto);

    void notifyPaymentCardInitiatedEmail(PaymentCardInitiatedNotificationData dto);
}
