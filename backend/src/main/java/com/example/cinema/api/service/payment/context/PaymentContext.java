package com.example.cinema.api.service.payment.context;

import com.example.cinema.api.domain.payment.PaymentType;
import com.example.cinema.api.dto.payment.OrderPaymentContext;
import com.example.cinema.api.dto.payment.PaymentUserContext;
import com.example.cinema.api.dto.payment.requests.PaymentRequestDTO;
import com.example.cinema.api.dto.payment.response.gateway.PaymentGatewayResult;
import com.example.cinema.api.service.payment.strategy.PaymentStrategy;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class PaymentContext {

    private final Map<PaymentType, PaymentStrategy<?>> strategies;

    public PaymentContext(Set<PaymentStrategy<?>> strategies) {
        this.strategies =
                strategies.stream()
                        .collect(Collectors.toMap(PaymentStrategy::getType, Function.identity()));
    }

    public PaymentGatewayResult execute(
            OrderPaymentContext purchase, PaymentUserContext user, PaymentRequestDTO request) {
        PaymentType paymentType = request.getPaymentType();
        PaymentStrategy<?> strategy = strategies.get(paymentType);

        if (strategy == null) {
            throw new IllegalArgumentException(
                    "No payment strategy found for type: " + paymentType);
        }

        return dispatch(strategy, purchase, user, request);
    }

    @SuppressWarnings("unchecked")
    private <T extends PaymentRequestDTO> PaymentGatewayResult dispatch(
            PaymentStrategy<T> strategy,
            OrderPaymentContext purchase,
            PaymentUserContext user,
            PaymentRequestDTO request) {
        T typed = strategy.getRequestType().cast(request);
        return strategy.process(purchase, user, typed);
    }
}
