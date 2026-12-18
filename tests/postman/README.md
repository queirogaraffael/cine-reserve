# Postman — CineReserve

Coleção e environment agnóstico para testar manualmente os endpoints da API do CineReserve no Postman.

## Arquivos
- `CineReserve.postman_collection.json`: coleção de requisições da API.
- `CineReserve.postman_environment.json`: template de variáveis de ambiente (sem credenciais ou URL fixa).

## Como importar e usar
1. No Postman, clique em **Import** e selecione `CineReserve.postman_collection.json` e `CineReserve.postman_environment.json`.
2. Selecione o environment **CineReserve Environment** no canto superior direito.
3. Preencha `base_url` com o endereço da instância que deseja testar (ex.: `http://localhost:8080`).
4. Para fluxos de pagamento com cartão (Mercado Pago Sandbox), preencha localmente as variáveis de cartão e `public_key_teste` (nunca commite valores reais ou tokens no repositório).
5. As variáveis `authToken`, `refreshToken`, `adminToken` e `createdUserId` podem ser preenchidas manualmente ou pelos scripts das requisições de login/cadastro.
