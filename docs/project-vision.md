# Visão do Projeto — Por que um Sistema de Cinema?

## Origem e Motivação

A escolha do domínio de cinema para o **CineReserve** não foi aleatória — ela nasceu de uma experiência prática durante o meu estágio na **Compass.UOL** como *Software Quality Engineer Intern* (Setembro de 2024 – Fevereiro de 2025).

Como desafio final do estágio, desenvolvi uma suíte completa de automação de testes de API, testes de carga e pipeline de CI/CD ([qa-api-pipeline](https://github.com/queirogaraffael/qa-api-pipeline)) sobre uma API didática de cinema em NestJS ([nestjs-cinema](https://github.com/juniorschmitz/nestjs-cinema)). Ao longo dos testes exploratórios e de carga com k6, ficaram evidentes diversos bugs reais sob estresse e limitações estruturais comuns a APIs básicas de CRUD.

A partir dessa vivência, decidi construir do zero o **CineReserve**: um sistema de reservas de cinema pensado não como um CRUD simples, mas como um projeto de engenharia de software capaz de lidar com a complexidade real que esse domínio exige em produção.

---

## Por que o domínio de cinema é um excelente desafio técnico?

Apesar de ser fácil de visualizar para qualquer pessoa, vender ingressos de cinema envolve problemas clássicos de sistemas distribuídos, consistência de dados e segurança:

- **Concorrência e consistência na reserva de assentos:** múltiplos usuários podem tentar escolher o mesmo assento ao mesmo tempo. O sistema precisa lidar com reserva temporária com expiração (TTL), bloqueio de venda duplicada e liberação automática de assentos expirados.
- **Pagamentos assíncronos e resiliência:** integração real com gateway de pagamento (Mercado Pago — PIX e Cartão), exigindo chaves de idempotência, validação de assinatura HMAC em webhooks, processamento assíncrono via fila (RabbitMQ), política de retentativas com *parking lot* e atualização de status em tempo real via Server-Sent Events (SSE).
- **Regras de negócio ricas:** gestão de filmes, gêneros, salas, assentos, exibições, sessões com validação de conflito de horário, promoções por cinema e cupons de desconto.
- **Controle de acesso (RBAC):** separação de permissões baseada em papéis e validação de propriedade de recursos (como administradores vinculados a cinemas específicos).
- **Segurança de autenticação e sessões:** autenticação stateless com JWT, rotação de Refresh Token, controle de sessões por dispositivo armazenadas no Redis e proteção contra tentativas de força bruta.
- **Arquitetura e qualidade automatizada:** separação pragmática em Arquitetura Limpa (`Controller -> UseCase -> Service -> Repository`) validada automaticamente por testes de arquitetura (**ArchUnit**), formatação e lint padronizados (**Spotless** + **Checkstyle**), cobertura com **JaCoCo**, análise estática no **SonarQube Cloud** e observabilidade com **Actuator, Prometheus e Grafana**.

---

## Objetivo

O **CineReserve** evolui de forma incremental (backend em Java/Spring Boot e frontend em Next.js) com foco em boas práticas de arquitetura, confiabilidade, testabilidade e clareza técnica — unindo a perspectiva de qualidade de software (QA) com o desenvolvimento backend e frontend.
