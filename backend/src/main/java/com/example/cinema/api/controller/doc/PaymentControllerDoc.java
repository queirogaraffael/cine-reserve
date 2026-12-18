package com.example.cinema.api.controller.doc;

import com.example.cinema.api.dto.payment.requests.PaymentMasterDTO;
import com.example.cinema.api.dto.payment.response.PaymentGetResponseDTO;
import com.example.cinema.api.dto.payment.response.PaymentResponseDTO;
import com.example.cinema.api.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Tag(name = "Payments")
public interface PaymentControllerDoc {

    @Operation(
            summary = "Processar pagamento (PIX ou CARTÃO)",
            description =
                    """
       Processa o pagamento de um pedido utilizando o método informado.

       Métodos suportados:

       • PIX \s
       Gera o QR Code e o código copia-e-cola para pagamento instantâneo.

       • CARTÃO \s
       Processa o pagamento utilizando um token de cartão previamente gerado.

       O campo `paymentMethod` determina qual estrutura deve ser enviada em `paymentDetails`.

       ---

       Exemplos

       Requisição PIX:

       ```json
       {
         "paymentMethod": "PIX",
         "paymentDetails": {}
       }
       ```

       Requisição CARTÃO:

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
       Após o processamento, a resposta retornará os dados específicos do método de pagamento utilizado.
      \s""")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "201",
                        description = "Pagamento criado com sucesso",
                        content = @Content(mediaType = "application/json")),
                @ApiResponse(
                        responseCode = "400",
                        description = "Dados de pagamento inválidos",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "Usuário não autenticado",
                        content = @Content),
                @ApiResponse(
                        responseCode = "404",
                        description = "Pedido não encontrado",
                        content = @Content)
            })
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<PaymentResponseDTO> processUnifiedPayment(
            @Parameter(description = "ID do pedido que será pago", example = "123") Long orderId,
            PaymentMasterDTO paymentMasterDTO,
            AuthenticatedUser principal);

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
                                "Dados de pagamento inválidos ou pedido não permite retentativa",
                        content = @Content),
                @ApiResponse(
                        responseCode = "401",
                        description = "Usuário não autenticado",
                        content = @Content),
                @ApiResponse(
                        responseCode = "404",
                        description = "Pedido não encontrado",
                        content = @Content)
            })
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<PaymentResponseDTO> retryPayment(
            @Parameter(description = "ID do pedido que será pago novamente", example = "123")
                    Long orderId,
            PaymentMasterDTO paymentMasterDTO,
            AuthenticatedUser principal);

    @Operation(
            summary = "Busca um pagamento pelo ID",
            description = "Retorna os detalhes de um pagamento específico")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Pagamento encontrado com sucesso"),
                @ApiResponse(responseCode = "404", description = "Pagamento não encontrado")
            })
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<PaymentGetResponseDTO> getById(Long id);

    @Operation(
            summary = "Buscar pagamento por ID do pedido",
            description =
                    "Busca o pagamento associado a um pedido específico do usuário autenticado")
    @ApiResponse(responseCode = "200", description = "Pagamento encontrado")
    @ApiResponse(responseCode = "404", description = "Pagamento não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @SecurityRequirement(name = "Bearer Authentication")
    ResponseEntity<PaymentGetResponseDTO> getPaymentByOrderId(
            Long orderId, AuthenticatedUser principal);

    @Operation(
            summary = "Conecta ao SSE para atualizações de pagamento",
            description =
                    "Estabelece uma conexão Server-Sent Events para receber atualizações de "
                            + "status de um pagamento em tempo real")
    @SecurityRequirement(name = "Bearer Authentication")
    SseEmitter subscribeToPaymentUpdates(Long orderId, AuthenticatedUser principal);
}
