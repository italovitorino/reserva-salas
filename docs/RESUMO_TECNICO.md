# Resumo técnico

Base para o Plano de Gerência de Configuração do projeto **reserva-salas**.

## 1. Classes e métodos

Contagem feita por reflexão sobre as classes compiladas. Considera os métodos declarados no código-fonte e **não** conta construtores, lambdas nem os métodos gerados pelo compilador (acessores de `record`, `values()` de `enum` etc.).

Pacote base: `br.pucminas.gcs.reservasalas`

| Pacote | Tipo | Espécie | Métodos |
|---|---|---|---|
| (raiz) | `ReservaSalasApplication` | classe | 1 |
| `config` | `ClockConfig` | classe | 2 |
| `config` | `DadosIniciais` | classe | 1 |
| `controller` | `ReservaController` | classe | 4 |
| `controller` | `SalaController` | classe | 4 |
| `controller` | `UsuarioController` | classe | 2 |
| `domain` | `Reserva` | classe (entidade) | 11 |
| `domain` | `Sala` | classe (entidade) | 6 |
| `domain` | `Usuario` | classe (entidade) | 3 |
| `domain` | `ValidadorReserva` | classe | 9 |
| `domain` | `StatusReserva` | enum | 0 |
| `dto` | `ErroResponse` | record (4 componentes) | 0 |
| `dto` | `ReservaRequest` | record (5 componentes) | 0 |
| `dto` | `ReservaResponse` | record (10 componentes) | 1 |
| `dto` | `SalaRequest` | record (2 componentes) | 0 |
| `dto` | `SalaResponse` | record (4 componentes) | 1 |
| `dto` | `UsuarioRequest` | record (2 componentes) | 0 |
| `dto` | `UsuarioResponse` | record (3 componentes) | 1 |
| `exception` | `GlobalExceptionHandler` | classe | 8 |
| `exception` | `RecursoNaoEncontradoException` | classe | 0 |
| `exception` | `ConflitoReservaException` | classe | 0 |
| `exception` | `RegraNegocioException` | classe | 0 |
| `repository` | `ReservaRepository` | interface | 2 |
| `repository` | `SalaRepository` | interface | 2 |
| `repository` | `UsuarioRepository` | interface | 1 |
| `service` | `ReservaService` | classe | 4 |
| `service` | `SalaService` | classe | 4 |
| `service` | `UsuarioService` | classe | 2 |

**Total: 28 tipos** (17 classes, 7 records, 3 interfaces e 1 enum) e **69 métodos**. O mínimo exigido é de 10 classes e 20 métodos; só as 17 classes comuns somam 61 métodos.

## 2. Testes

| Tipo | Onde | Ferramentas | Quantidade | Comando |
|---|---|---|---|---|
| Unidade | `src/test/java/.../unit` | JUnit 5, Mockito, AssertJ (Surefire) | **35** | `./mvnw test` |
| Integração | `src/test/java/.../integration` | Spring Boot Test, MockMvc, H2 (Failsafe) | **27** | `./mvnw verify -DskipUTs=true` |
| Aceitação | `src/test/java/.../acceptance` e `src/test/resources/features` | Cucumber, RestAssured (profile `acceptance`) | **6** cenários (4 funcionais e 2 não funcionais) | `./mvnw -Pacceptance test -DbaseUrl=...` |

Detalhamento:

- **Unidade:** `ValidadorReservaTest` (21), `ReservaServiceTest` (7), `SalaServiceTest` (4), `UsuarioServiceTest` (3).
- **Integração:** `ReservaControllerIT` (10), `SalaControllerIT` (8), `UsuarioControllerIT` (5), `ReservaRepositoryIT` (4).
- **Aceitação:** `reservas.feature` (4), `desempenho.feature` (2).

Os testes de aceitação são caixa-preta: usam apenas HTTP e não carregam o contexto do Spring.

## 3. Versões

| Item | Versão |
|---|---|
| Java (projeto, pipeline e imagem) | 21 |
| JDK usado na verificação local | Oracle JDK 25.0.4.1, compilando com `release=21` |
| Spring Boot | 3.5.16 |
| Spring Framework | 6.2.19 |
| Spring Data (BOM) | 2025.0.13 |
| Hibernate ORM | 6.6.53.Final |
| Hibernate Validator | 8.0.3.Final |
| Tomcat embutido | 10.1.55 |
| H2 | 2.3.232 |
| Maven (via wrapper) | 3.9.16 |
| Maven Wrapper | 3.3.4 (tipo `only-script`) |
| Surefire / Failsafe | 3.5.6 |
| JaCoCo | 0.8.16 |
| JUnit Jupiter | 5.12.2 |
| Mockito | 5.17.0 |
| AssertJ | 3.27.7 |
| Cucumber | 7.23.0 |
| RestAssured | 5.5.7 |
| Imagem base | `eclipse-temurin:21-jre` |
| Agente do Semaphore | `f1-standard-2`, `ubuntu2404` |

## 4. Itens de configuração

| Item | Finalidade |
|---|---|
| `pom.xml` | Dependências, versões, plugins e profiles de build e teste |
| `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties` | Fixam a versão do Maven usada por todos e pelo pipeline |
| `src/main/java/**` | Código-fonte da aplicação |
| `src/main/resources/application.properties` | Configuração da aplicação (porta, banco, health) |
| `src/test/java/**/unit` | Testes de unidade |
| `src/test/java/**/integration` | Testes de integração |
| `src/test/java/**/acceptance`, `src/test/resources/features/*.feature` | Testes de aceitação e especificação em Gherkin |
| `Dockerfile` | Imagem de runtime entregue aos usuários |
| `.dockerignore` | Limita o contexto do build da imagem ao jar |
| `.semaphore/semaphore.yml` | Etapa 1: build, testes de unidade, testes de integração e empacotamento |
| `.semaphore/acceptance.yml` | Etapa 2: teste de aceitação no container e push da imagem com a tag do SHA |
| `.semaphore/release.yml` | Etapa 3: publicação da imagem versionada e smoke test |
| `scripts/wait-for-health.sh` | Espera a aplicação ficar saudável |
| `scripts/smoke-test-release.sh` | Testa a imagem publicada, como um usuário faria |
| `.gitignore` | Arquivos fora do controle de versão |
| `.gitattributes` | Normalização de fim de linha (LF nos scripts executados no Linux) |
| `README.md` | Uso, testes, pipeline e implantação |
| `CHANGELOG.md` | Histórico de mudanças por versão |
| `docs/RESUMO_TECNICO.md` | Este documento |

Fora do repositório:

| Item | Onde fica |
|---|---|
| Secret `dockerhub` (`DOCKER_USERNAME`, `DOCKER_PASSWORD`) | Painel do Semaphore |
| Jar da versão (`reserva-salas.jar`) | Artefatos do workflow no Semaphore |
| Imagens (`<sha>`, `1.0.<n>`, `latest`) | Docker Hub |

## 5. Controle de mudanças

- **Branch principal:** `main`, sempre em estado entregável. Cada push nela dispara o pipeline.
- **Branches de trabalho:** curtas, com prefixo por tipo. Usadas: `build/base-projeto`, `feat/dominio`, `feat/api`, `test/unidade`, `test/integracao`, `test/aceitacao`, `ci/semaphore`, `docs/documentacao`.
- **Integração:** `git merge --no-ff`, para preservar no histórico cada branch integrada.
- **Commits:** pequenos, no padrão [Conventional Commits](https://www.conventionalcommits.org/pt-br/) (`feat:`, `test:`, `ci:`, `build:`, `docs:`, `chore:`).
- **Consulta:** `git log --oneline --graph`.

## 6. Versionamento

- **Baselines do código:** SemVer, com tag Git anotada (`v1.0.0`) e registro no `CHANGELOG.md`.
- **Imagem Docker:** `1.0.<n>`, em que `<n>` é o `SEMAPHORE_WORKFLOW_NUMBER` (contador de workflows da branch). Cada entrega gera uma versão nova.
- **Relação entre as duas:** a tag Git marca uma baseline da linha `1.0`; o número da imagem identifica cada entrega dessa linha. Por isso a imagem da baseline `v1.0.0` é `1.0.1` (se for o primeiro workflow da `main`), e não `1.0.0`. Ao mudar a versão MAJOR ou MINOR, atualize o prefixo em `.semaphore/release.yml`, a versão no `pom.xml` e o `CHANGELOG.md`.
- **Rastreabilidade:** cada imagem também é publicada com o SHA do commit, o que liga a versão entregue ao código exato.
- **Reversão:** as versões anteriores continuam no Docker Hub; basta executar `docker run` com a tag desejada.

## 7. Pipeline

| Etapa | Conteúdo | Passa para a próxima se |
|---|---|---|
| 1. Commit | Build → unidade → integração → empacotamento (jar publicado como artefato) | Todos os blocos passam e a branch é `main` |
| 2. Teste de Aceitação | Imagem com o jar da Etapa 1 → container → Cucumber → push com a tag do SHA | Todos os cenários passam e a branch é `main` |
| 3. Lançamento | Retag para `1.0.<n>` e `latest` → push no Docker Hub → smoke test da imagem publicada | Fim do pipeline |

O mesmo jar atravessa as três etapas (*build once*): nada é recompilado para gerar a imagem entregue.
