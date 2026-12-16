package com.example.cinema.api.domain.payment;

import com.example.cinema.api.domain.order.Order;
import com.example.cinema.api.domain.payment.exception.InvalidPaymentStatusException;
import com.example.cinema.api.domain.payment.exception.InvalidTransactionIdException;
import com.example.cinema.api.domain.payment.exception.OrderRequiredException;
import com.example.cinema.api.domain.payment.exception.PaymentMethodRequiredException;
import com.example.cinema.api.domain.payment.exception.PaymentValidationException;
import com.example.cinema.api.domain.payment.exception.TransactionAlreadyRegisteredException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "order_payment")
public class OrderPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, unique = true)
    private String idempotencyKey;

    @Version private Long version;

    private LocalDateTime paymentDate;

    private String providerPaymentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentType paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus;

    private String statusDetail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @ToString.Exclude
    private Order order;

    @OneToMany(mappedBy = "orderPayment", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<PaymentTransaction> transactions = new ArrayList<>();

    public OrderPayment(Order order, PaymentType paymentMethod, String idempotencyKey) {

        if (order == null) {
            throw new OrderRequiredException("O pedido Ã© obrigatÃ³rio para criar um pagamento.");
        }

        if (paymentMethod == null) {
            throw new PaymentMethodRequiredException("O mÃ©todo de pagamento Ã© obrigatÃ³rio.");
        }

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new PaymentValidationException(
                    "A chave de idempotÃªncia Ã© obrigatÃ³ria para criar um pagamento.");
        }

        this.order = order;
        this.paymentMethod = paymentMethod;
        this.paymentDate = LocalDateTime.now();
        this.paymentStatus = PaymentStatus.PENDING;
        this.idempotencyKey = idempotencyKey;
    }

    private void moveToStatus(PaymentStatus newStatus) {
        this.paymentStatus = this.paymentStatus.transitionTo(newStatus);
    }

    public void setProviderPaymentId(String providerPaymentId) {

        if (providerPaymentId == null || providerPaymentId.isBlank()) {
            throw new InvalidTransactionIdException("providerPaymentId invÃ¡lido.");
        }

        if (this.providerPaymentId != null) {
            throw new TransactionAlreadyRegisteredException("providerPaymentId jÃ¡ registrado.");
        }

        this.providerPaymentId = providerPaymentId;
    }

    public void registerTransaction(
            PaymentStatus newStatus,
            String source,
            String details,
            LocalDateTime gatewayTimestamp) {
        if (newStatus == null || newStatus == PaymentStatus.UNKNOWN) {
            throw new InvalidPaymentStatusException("Status invalido: " + newStatus);
        }

        moveToStatus(newStatus);
        this.statusDetail = details;

        this.transactions.add(
                new PaymentTransaction(this, newStatus, source, details, gatewayTimestamp));
    }
}
