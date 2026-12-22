package com.example.cinema.api.usecase.payment;

import com.example.cinema.api.domain.payment.event.PaymentCardInitiatedEvent;
import com.example.cinema.api.dto.email.PaymentCardInitiatedNotificationData;
import com.example.cinema.api.dto.user.UserContactDTO;
import com.example.cinema.api.gateway.EmailGateway;
import com.example.cinema.api.service.UserService;
import org.springframework.stereotype.Component;

@Component
public class NotifyPaymentCardInitiatedUseCase {

    private final EmailGateway emailGateway;
    private final UserService userService;

    public NotifyPaymentCardInitiatedUseCase(EmailGateway emailGateway, UserService userService) {
        this.emailGateway = emailGateway;
        this.userService = userService;
    }

    public void execute(PaymentCardInitiatedEvent event) {
        UserContactDTO user =
                userService.findContactByIdOrThrow(
                        event.getUserId(),
                        "Usuário não encontrado para notificação de pagamento: userId="
                                + event.getUserId()
                                + ", paymentId="
                                + event.getIdPayment());

        PaymentCardInitiatedNotificationData notificationData =
                new PaymentCardInitiatedNotificationData(
                        user.name(), user.email(), event.getPaymentDate(), event.getTotalPrice());

        emailGateway.notifyPaymentCardInitiatedEmail(notificationData);
    }
}
