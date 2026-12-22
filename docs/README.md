# Documentação — CineReserve

Índice central da documentação técnica e arquitetural do projeto.

## Visão do Projeto
- [Por que o domínio de Cinema?](project-vision.md)

## Arquitetura
- [Arquitetura Limpa e Camadas](architecture/clean-architecture.md)
- [Modelo de Domínio](architecture/domain-model.md)

## Decisões (ADRs)
- [001 — Escolha do Banco de Dados](decisions/001-database-choice.md)
- [002 — Envio de E-mails Orientado a Eventos](decisions/002-event-driven-email.md)
- [003 — Estratégia de Sessões com Redis](decisions/003-redis-session-strategy.md)

## API e Integrações
- [Especificação de Webhooks](api/webhook-spec.md)
- Documentação OpenAPI interativa gerada dinamicamente pelo SpringDoc em `/swagger-ui.html` e `/v3/api-docs`.

## Segurança
- [Fluxo de Autenticação e Sessões](security/auth-flow.md)
- [Conformidade e LGPD](security/lgpd-compliance.md)

## Testes e Qualidade
- [Estratégia de Testes](testing/strategy.md)
- [Guardrails do Projeto](testing/guardrails.md)
- Coleção e environment do Postman em [tests/postman/](../tests/postman/README.md)
