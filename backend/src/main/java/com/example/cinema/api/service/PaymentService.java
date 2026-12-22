package com.example.cinema.api.service;

import com.example.cinema.api.domain.payment.OrderPayment;
import com.example.cinema.api.domain.payment.PaymentStatus;
import com.example.cinema.api.domain.payment.exception.PaymentNotFoundException;
import com.example.cinema.api.dto.payment.response.PaymentGetResponseDTO;
import com.example.cinema.api.repository.OrderPaymentRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final OrderPaymentRepository paymentRepository;

    public PaymentService(OrderPaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderPayment> findAllByOrderIdIn(List<Long> orderIds) {
        return paymentRepository.findAllByOrderIdIn(orderIds);
    }

    @Transactional(readOnly = true)
    public Optional<OrderPayment> findLatestByOrderId(Long orderId) {
        return paymentRepository.findFirstByOrderIdOrderByPaymentDateDesc(orderId);
    }

    @Transactional(readOnly = true)
    public long countByOrderId(Long orderId) {
        return paymentRepository.countByOrderId(orderId);
    }

    @Transactional
    public OrderPayment save(OrderPayment payment) {
        return paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public OrderPayment findByIdOrThrow(Long idPayment, String notFoundMessage) {
        return paymentRepository
                .findById(idPayment)
                .orElseThrow(() -> new PaymentNotFoundException(notFoundMessage));
    }

    @Transactional(readOnly = true)
    public PaymentStatus findStatusByIdOrThrow(Long idPayment) {
        return paymentRepository
                .findStatusById(idPayment)
                .orElseThrow(
                        () ->
                                new PaymentNotFoundException(
                                        "Payment " + idPayment + " não encontrado."));
    }

    @Transactional(readOnly = true)
    public PaymentGetResponseDTO findPaymentByIdOrThrow(Long idPayment) {
        return paymentRepository
                .findPaymentById(idPayment)
                .orElseThrow(
                        () ->
                                new PaymentNotFoundException(
                                        "Pagamento com ID " + idPayment + " não encontrado."));
    }

    @Transactional(readOnly = true)
    public PaymentGetResponseDTO findPaymentByOrderIdAndUserIdOrThrow(Long orderId, UUID userId) {
        return paymentRepository
                .findPaymentDtoByOrderIdAndUserId(orderId, userId)
                .orElseThrow(
                        () ->
                                new PaymentNotFoundException(
                                        "Pagamento para o pedido: "
                                                + orderId
                                                + " não encontrado/não disponível."));
    }

    @Transactional
    public int expirePendingPaymentsOlderThan(LocalDateTime cutoff) {
        return paymentRepository.expirePendingPaymentsOlderThan(cutoff);
    }
}
