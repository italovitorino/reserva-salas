# Changelog

Todas as mudanças relevantes deste projeto são registradas neste arquivo.

O formato segue o [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e o projeto adota o [Versionamento Semântico](https://semver.org/lang/pt-BR/).

## [Não lançado]

### Adicionado

- Exemplos de uso da API no PowerShell, no README.

## [1.0.0] - 2026-11-29

### Adicionado

- API REST para salas, usuários e reservas, com as regras de negócio RN01 a RN09.
- Respostas de erro padronizadas em JSON (400, 404, 409 e 422).
- Dados iniciais de demonstração e verificação de saúde em `/actuator/health`.
- Testes de unidade (JUnit 5 e Mockito), de integração (Spring Boot Test, MockMvc e H2) e de aceitação (Cucumber e RestAssured).
- Relatório de cobertura com JaCoCo.
- Imagem Docker de runtime.
- Pipeline no Semaphore CI com as etapas de Commit, Teste de Aceitação e Lançamento.
- README e resumo técnico.

[Não lançado]: https://github.com/italovitorino/reserva-salas/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/italovitorino/reserva-salas/releases/tag/v1.0.0
