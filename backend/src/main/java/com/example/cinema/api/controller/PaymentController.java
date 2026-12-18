package com.example.cinema.api.controller;

import com.example.cinema.api.controller.doc.PaymentControllerDoc;
import com.example.cinema.api.dto.payment.requests.PaymentMasterDTO;
import com.example.cinema.api.dto.payment.response.PaymentGetResponseDTO;
import com.example.cinema.api.dto.payment.response.PaymentResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.payment.GetPaymentByIdUseCase;
import com.example.cinema.api.usecase.payment.GetPaymentByOrderIdUseCase;
import com.example.cinema.api.usecase.payment.ProcessPaymentUseCase;
import com.example.cinema.api.usecase.payment.RetryPaymentUseCase;
import com.example.cinema.api.usecase.payment.SubscribePaymentSseUseCase;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/payments")
public class PaymentController implements PaymentControllerDoc {

    private final ProcessPaymentUseCase processPaymentUseCase;
    private final RetryPaymentUseCase retryPaymentUseCase;
    private final GetPaymentByIdUseCase getPaymentByIdUseCase;
    private final GetPaymentByOrderIdUseCase getPaymentByOrderIdUseCase;
    private final SubscribePaymentSseUseCase subscribePaymentSseUseCase;
    private final CacheControl noCache;

    public PaymentController(
            ProcessPaymentUseCase processPaymentUseCase,
            RetryPaymentUseCase retryPaymentUseCase,
            GetPaymentByIdUseCase getPaymentByIdUseCase,
            GetPaymentByOrderIdUseCase getPaymentByOrderIdUseCase,
            SubscribePaymentSseUseCase subscribePaymentSseUseCase,
            @Qualifier("noCachePrivate") CacheControl noCache) {
        this.processPaymentUseCase = processPaymentUseCase;
        this.retryPaymentUseCase = retryPaymentUseCase;
        this.getPaymentByIdUseCase = getPaymentByIdUseCase;
        this.getPaymentByOrderIdUseCase = getPaymentByOrderIdUseCase;
        this.subscribePaymentSseUseCase = subscribePaymentSseUseCase;
        this.noCache = noCache;
    }

    @Override
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/orders/{orderId}")
    public ResponseEntity<PaymentResponseDTO> processUnifiedPayment(
            @PathVariable Long orderId,
            @Valid @RequestBody PaymentMasterDTO paymentMasterDTO,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        PaymentResponseDTO paymentResponse =
                processPaymentUseCase.execute(
                        orderId,
                        paymentMasterDTO.getPaymentDetails(),
                        principal.getId(),
                        paymentMasterDTO.getIdempotencyKey());

        URI uri =
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(paymentResponse.getPaymentId())
                        .toUri();

        return ResponseEntity.created(uri).body(paymentResponse);
    }

    @Override
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/orders/{orderId}/retry")
    public ResponseEntity<PaymentResponseDTO> retryPayment(
            @PathVariable Long orderId,
            @Valid @RequestBody PaymentMasterDTO paymentMasterDTO,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        PaymentResponseDTO paymentResponse =
                retryPaymentUseCase.execute(
                        orderId,
                        paymentMasterDTO.getPaymentDetails(),
                        principal.getId(),
                        paymentMasterDTO.getIdempotencyKey());

        URI uri =
                ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path("/api/payments/{id}")
                        .buildAndExpand(paymentResponse.getPaymentId())
                        .toUri();

        return ResponseEntity.created(uri).body(paymentResponse);
    }

    @Override
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<PaymentGetResponseDTO> getById(@PathVariable Long id) {
        PaymentGetResponseDTO response = getPaymentByIdUseCase.execute(id);
        return ResponseEntity.ok().cacheControl(noCache).body(response);
    }

    @Override
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/by-order/{orderId}")
    public ResponseEntity<PaymentGetResponseDTO> getPaymentByOrderId(
            @PathVariable Long orderId, @AuthenticationPrincipal AuthenticatedUser principal) {
        PaymentGetResponseDTO responseDTO =
                getPaymentByOrderIdUseCase.execute(orderId, principal.getId());
        return ResponseEntity.ok().cacheControl(noCache).body(responseDTO);
    }

    @Override
    @PreAuthorize("hasRole('USER')")
    @GetMapping(value = "/{orderId}/sse", produces = "text/event-stream")
    public SseEmitter subscribeToPaymentUpdates(
            @PathVariable Long orderId, @AuthenticationPrincipal AuthenticatedUser principal) {
        return subscribePaymentSseUseCase.execute(orderId, principal.getId());
    }
}
