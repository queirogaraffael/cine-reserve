package com.example.cinema.api.controller;

import com.example.cinema.api.dto.payment.requests.PaymentMasterDTO;
import com.example.cinema.api.dto.payment.response.PaymentGetResponseDTO;
import com.example.cinema.api.dto.payment.response.PaymentResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import com.example.cinema.api.usecase.payment.GetPaymentByIdUseCase;
import com.example.cinema.api.usecase.payment.GetPaymentByOrderIdUseCase;
import com.example.cinema.api.usecase.payment.ProcessPaymentUseCase;
import com.example.cinema.api.usecase.payment.RetryPaymentUseCase;
import com.example.cinema.api.usecase.payment.SubscribePaymentSseUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Payments")
public class PaymentController {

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

    @Operation(
            summary = "Processar pagamento (PIX ou CARTÃƒO)",
            description =
                    """
       Processa o pagamento de um pedido utilizando o mÃ©todo informado.

       MÃ©todos suportados:

       â€¢ PIX \s
       Gera o QR Code e o cÃ³digo copia-e-cola para pagamento instantÃ¢neo.

       â€¢ CARTÃƒO \s
       Processa o pagamento utilizando um token de cartÃ£o previamente gerado.

       O campo `paymentMethod` determina qual estrutura deve ser enviada em `paymentDetails`.

       ---

       Exemplos

       RequisiÃ§Ã£o PIX:

       ```json
       {
         "paymentMethod": "PIX",
         "paymentDetails": {}
       }
       ```

       RequisiÃ§Ã£o CARTÃƒO:

       ```json
       {
         "paymentMethod": "CARD",
         "paymentDetails": {
           "card_token": "tok_123456",
           "payment_method_id": "visa",
           "installments": 3
         }
       }
       ```

       ---
      \s
       ApÃ³s o processamento, a resposta retornarÃ¡ os dados especÃ­ficos do mÃ©todo de pagamento utilizado.
      \s""")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "201",
                        description = "Pagamento criado com sucesso",
                        content = @Content(mediaType = "application/json")),
                @ApiResponse(
                        responseCode = "400",
                        description = "Dados de pagamento invÃ¡lidos",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "UsuÃ¡rio nÃ£o autenticado",
                        content = @Content),
                @ApiResponse(
                        responseCode = "404",
                        description = "Pedido nÃ£o encontrado",
                        content = @Content)
            })
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer Authentication")
    @PostMapping("/orders/{orderId}")
    public ResponseEntity<PaymentResponseDTO> processUnifiedPayment(
            @Parameter(description = "ID do pedido que serÃ¡ pago", example = "123") @PathVariable
                    Long orderId,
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

    @Operation(
            summary = "Tentar pagamento novamente",
            description =
                    "Tenta realizar o pagamento de um pedido novamente. Remove o pagamento "
                            + "anterior caso exista e processa um novo se o pedido estiver "
                            + "aguardando pagamento.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "201",
                        description = "Pagamento retentado com sucesso",
                        content = @Content(mediaType = "application/json")),
                @ApiResponse(
                        responseCode = "400",
                        description =
                                "Dados de pagamento invÃ¡lidos ou pedido nÃ£o permite retentativa",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "UsuÃ¡rio nÃ£o autenticado",
                        content = @Content),
                @ApiResponse(
                        responseCode = "404",
                        description = "Pedido nÃ£o encontrado",
                        content = @Content)
            })
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer Authentication")
    @PostMapping("/orders/{orderId}/retry")
    public ResponseEntity<PaymentResponseDTO> retryPayment(
            @Parameter(description = "ID do pedido que serÃ¡ pago novamente", example = "123")
                    @PathVariable
                    Long orderId,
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

    @Operation(
            summary = "Busca um pagamento pelo ID",
            description = "Retorna os detalhes de um pagamento especÃ­fico")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Pagamento encontrado com sucesso"),
                @ApiResponse(responseCode = "404", description = "Pagamento nÃ£o encontrado")
            })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/{id}")
    public ResponseEntity<PaymentGetResponseDTO> getById(@PathVariable Long id) {

        PaymentGetResponseDTO response = getPaymentByIdUseCase.execute(id);

        return ResponseEntity.ok().cacheControl(noCache).body(response);
    }

    @Operation(
            summary = "Buscar pagamento por ID do pedido",
            description =
                    "Busca o pagamento associado a um pedido especÃ­fico do usuÃ¡rio autenticado")
    @ApiResponse(responseCode = "200", description = "Pagamento encontrado")
    @ApiResponse(responseCode = "404", description = "Pagamento nÃ£o encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/by-order/{orderId}")
    public ResponseEntity<PaymentGetResponseDTO> getPaymentByOrderId(
            @PathVariable Long orderId, @AuthenticationPrincipal AuthenticatedUser principal) {

        PaymentGetResponseDTO responseDTO =
                getPaymentByOrderIdUseCase.execute(orderId, principal.getId());

        return ResponseEntity.ok().cacheControl(noCache).body(responseDTO);
    }

    @Operation(
            summary = "Conecta ao SSE para atualizaÃ§Ãµes de pagamento",
            description =
                    "Estabelece uma conexÃ£o Server-Sent Events para receber atualizaÃ§Ãµes de "
                            + "status de um pagamento em tempo real")
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping(value = "/{orderId}/sse", produces = "text/event-stream")
    public SseEmitter subscribeToPaymentUpdates(
            @PathVariable Long orderId, @AuthenticationPrincipal AuthenticatedUser principal) {
        return subscribePaymentSseUseCase.execute(orderId, principal.getId());
    }
}
