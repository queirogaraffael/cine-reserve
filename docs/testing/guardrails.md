# Guardrails do Projeto

O `cine-reserve` adota travas automatizadas em três frentes (local, build e CI) para garantir conformidade arquitetural, qualidade de código e segurança antes do merge na `develop` e `main`.

## 1. Qualidade e Arquitetura

### Backend (`backend/`)
- **ArchUnit (`ArchitectureTest`):** valida automaticamente o fluxo `Controller -> UseCase -> Service -> Repository`, o isolamento de `domain/` e `util/`, a delegação de `listener/` e `scheduler/`, e as convenções de nomenclatura (`security/` sem sufixo `Service`, `gateway/` sem sufixo `Port`).
- **Spotless & Checkstyle:** formatação padronizada (Google Java Format AOSP) e análise estática de estilo — incluindo bloqueio de nomes qualificados inline fora de expressões JPQL (`SELECT new ...`) — executadas no job `backend-quality`.
- **JaCoCo & SonarQube Cloud:** cobertura mínima de testes (meta de 80%) e análise contínua de code smells/bugs no CI.

### Frontend (`frontend/`)
- **ESLint & TypeScript:** `npm run lint` e `npx tsc --noEmit` obrigatórios no job `frontend-ci`.
- **Vitest Coverage:** `npm run test:coverage` com piso mínimo inicial de **70%** (`lines`, `statements`, `functions`, `branches`), excluindo `src/app/layout.tsx` e arquivos de teste.

## 2. Git Hooks Locais (`.githooks/`)

Os hooks versionados em `.githooks/` são opcionais e ativados manualmente por clone com:

```bash
git config core.hooksPath .githooks
```

- **`commit-msg`:** valida o padrão Conventional Commits (`feat`, `fix`, `refactor`, `chore`, `docs`, `test`, `style`, `perf`, `build`, `ci`).
- **`pre-commit`:**
  - Bloqueia arquivos sensíveis no stage (`.env`, `.env.*`, `*.pem`, `*.key`).
  - Roda `spotless:check` apenas quando há arquivos `.java` em `backend/`.
  - Roda `lint` e `typecheck` apenas quando há arquivos alterados em `frontend/src/`.

## 3. Segurança no CI (`.github/workflows/security.yml`)

Executado em `push` e `pull_request` para `main` e `develop`:
- **Gitleaks:** varredura de segredos e credenciais no histórico e nos diffs.
- **Trivy (`fs`):** varredura de vulnerabilidades (`HIGH` e `CRITICAL`) em dependências e arquivos de infraestrutura.

## 4. Pull Requests e `CI Gate`

- Todo PR segue o checklist de `.github/PULL_REQUEST_TEMPLATE.md`.
- O job agregador **`CI Gate`** em `.github/workflows/ci.yml` consolida os resultados de backend e frontend para liberação do merge.
