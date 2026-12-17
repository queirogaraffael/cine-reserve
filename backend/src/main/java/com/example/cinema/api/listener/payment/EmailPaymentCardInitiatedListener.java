package com.example.cinema.api.listener.payment;

import com.example.cinema.api.domain.payment.event.PaymentCardInitiatedEvent;
import com.example.cinema.api.domain.user.exception.UserNotFoundException;
import com.example.cinema.api.dto.email.PaymentCardInitiatedNotificationData;
import com.example.cinema.api.gateway.EmailGateway;
import com.example.cinema.api.gateway.email.exception.EmailSendException;
import com.example.cinema.api.repository.UserRepository;
import com.example.cinema.api.repository.projection.UserNameEmailProjection;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Slf4j
public class EmailPaymentCardInitiatedListener {

    private final EmailGateway emailService;
    private final UserRepository userRepositoryJpa;

    public EmailPaymentCardInitiatedListener(
            EmailGateway emailService, UserRepository userRepositoryJpa) {
        this.emailService = emailService;
        this.userRepositoryJpa = userRepositoryJpa;
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePaymentInitiated(PaymentCardInitiatedEvent event) {

        try {
            UserNameEmailProjection user =
                    userRepositoryJpa
                            .findProjectedById(event.getUserId())
                            .orElseThrow(
                                    () ->
                                            new UserNotFoundException(
                                                    "Usuário não encontrado para notificação de pagamento: userId="
                                                            + event.getUserId()
                                                            + ", paymentId="
                                                            + event.getIdPayment()));

            PaymentCardInitiatedNotificationData notificationData =
                    new PaymentCardInitiatedNotificationData(
                            user.getName(),
                            user.getEmail(),
                            event.getPaymentDate(),
                            event.getTotalPrice());

            emailService.notifyPaymentCardInitiatedEmail(notificationData);

        } catch (EmailSendException e) {
            log.error(
                    "Falha ao enviar e-mail de pagamento com cartão iniciado: paymentId={}, userId={}",
                    event.getIdPayment(),
                    event.getUserId(),
                    e);

        } catch (UserNotFoundException e) {
            log.error(
                    "Dados não encontrados durante notificação de pagamento: paymentId={}, userId={}",
                    event.getIdPayment(),
                    event.getUserId());

        } catch (Exception e) {
            log.error(
                    "Erro inesperado ao processar notificação de pagamento com cartão: paymentId={}, userId={}",
                    event.getIdPayment(),
                    event.getUserId(),
                    e);
        }
    }
}
