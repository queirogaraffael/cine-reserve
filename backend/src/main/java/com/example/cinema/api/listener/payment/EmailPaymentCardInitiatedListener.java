package com.example.cinema.api.listener.payment;

import com.example.cinema.api.domain.payment.event.PaymentCardInitiatedEvent;
import com.example.cinema.api.domain.user.exception.UserNotFoundException;
import com.example.cinema.api.gateway.email.exception.EmailSendException;
import com.example.cinema.api.usecase.payment.NotifyPaymentCardInitiatedUseCase;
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

    private final NotifyPaymentCardInitiatedUseCase notifyPaymentCardInitiatedUseCase;

    public EmailPaymentCardInitiatedListener(
            NotifyPaymentCardInitiatedUseCase notifyPaymentCardInitiatedUseCase) {
        this.notifyPaymentCardInitiatedUseCase = notifyPaymentCardInitiatedUseCase;
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePaymentInitiated(PaymentCardInitiatedEvent event) {
        try {
            notifyPaymentCardInitiatedUseCase.execute(event);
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
