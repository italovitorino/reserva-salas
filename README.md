# Reserva de Salas

API REST para cadastrar salas e usuários e gerenciar reservas de horário, desenvolvida como trabalho prático de **Gerência de Configuração e Evolução de Software** (PUC Minas).

O foco do projeto é o **pipeline de implantação**: cada commit na `main` é compilado, testado, validado em um container e publicado como imagem Docker versionada.

**Stack:** Java 21 · Spring Boot 3.5 · Spring Data JPA · H2 em memória · Maven Wrapper · JUnit 5 · Cucumber · RestAssured · Docker · Semaphore CI

## Regras de negócio

| Regra | Descrição | Resposta ao violar |
|---|---|---|
| RN01 | O fim da reserva deve ser posterior ao início | 422 |
| RN02 | Duração mínima de 30 minutos e máxima de 4 horas | 422 |
| RN03 | Reserva entre 07:00 e 22:00, no mesmo dia | 422 |
| RN04 | Não é permitido reservar no passado | 422 |
| RN05 | Participantes entre 1 e a capacidade da sala | 422 |
| RN06 | A sala precisa estar ativa | 422 |
| RN07 | Sem sobreposição com outra reserva ativa da mesma sala (intervalo semiaberto: terminar às 10:00 não conflita com começar às 10:00) | 409 |
| RN08 | Só é possível cancelar reservas ativas e futuras | 422 |
| RN09 | O email do usuário é único | 422 |

O horário de referência é o de `America/Sao_Paulo`.

## Endpoints

| Método | Caminho | Descrição |
|---|---|---|
| POST | `/api/salas` | Cadastra uma sala |
| GET | `/api/salas` | Lista as salas |
| GET | `/api/salas/{id}` | Consulta uma sala |
| PATCH | `/api/salas/{id}/desativar` | Desativa uma sala |
| POST | `/api/usuarios` | Cadastra um usuário |
| GET | `/api/usuarios/{id}` | Consulta um usuário |
| POST | `/api/reservas` | Cria uma reserva |
| GET | `/api/reservas?salaId=&data=` | Lista reservas (filtros opcionais, data em `AAAA-MM-DD`) |
| GET | `/api/reservas/{id}` | Consulta uma reserva |
| PATCH | `/api/reservas/{id}/cancelar` | Cancela uma reserva |
| GET | `/actuator/health` | Verificação de saúde |

A aplicação sobe com 3 salas e 1 usuário de exemplo (ids a partir de 1). Os exemplos abaixo são para bash; para o PowerShell, veja [Exemplos no PowerShell](#exemplos-no-powershell).

```bash
# Cadastrar sala
curl -X POST http://localhost:8080/api/salas \
  -H "Content-Type: application/json" \
  -d '{"nome":"Sala 202","capacidade":20}'

# Listar salas
curl http://localhost:8080/api/salas

# Consultar e desativar sala
curl http://localhost:8080/api/salas/1
curl -X PATCH http://localhost:8080/api/salas/3/desativar

# Cadastrar e consultar usuário
curl -X POST http://localhost:8080/api/usuarios \
  -H "Content-Type: application/json" \
  -d '{"nome":"Ana","email":"ana@exemplo.br"}'
curl http://localhost:8080/api/usuarios/1

# Criar reserva (use uma data futura)
curl -X POST http://localhost:8080/api/reservas \
  -H "Content-Type: application/json" \
  -d '{"salaId":1,"usuarioId":1,"inicio":"2030-01-15T10:00:00","fim":"2030-01-15T11:00:00","participantes":5}'

# Listar, consultar e cancelar reservas
curl "http://localhost:8080/api/reservas?salaId=1&data=2030-01-15"
curl http://localhost:8080/api/reservas/1
curl -X PATCH http://localhost:8080/api/reservas/1/cancelar
```

Os erros seguem um formato único (códigos 400, 404, 409 e 422):

```json
{
  "timestamp": "2030-01-10T12:00:00-03:00",
  "status": 409,
  "erro": "Conflito de reserva",
  "mensagem": "RN07: já existe uma reserva ativa para a sala neste horário"
}
```

## Exemplos no PowerShell

No PowerShell 7 (`pwsh`), os mesmos pedidos podem ser feitos com `Invoke-RestMethod`, que já devolve o JSON como objeto. O Windows PowerShell 5.1 exibe os acentos incorretamente, porque lê a resposta como ISO-8859-1.

```powershell
# Listar salas
Invoke-RestMethod http://localhost:8080/api/salas

# Cadastrar sala
Invoke-RestMethod -Method Post http://localhost:8080/api/salas -ContentType "application/json" -Body '{"nome":"Sala 202","capacidade":20}'

# Criar reserva (use uma data futura)
Invoke-RestMethod -Method Post http://localhost:8080/api/reservas -ContentType "application/json" -Body '{"salaId":1,"usuarioId":1,"inicio":"2030-01-15T10:00:00","fim":"2030-01-15T11:00:00","participantes":5}'
```

## Como rodar localmente

Requisito: JDK 21 ou superior com `JAVA_HOME` configurado. O Maven é baixado pelo wrapper. No Windows (cmd ou PowerShell), use `.\mvnw.cmd` no lugar de `./mvnw`.

```bash
./mvnw spring-boot:run
```

A API fica em `http://localhost:8080`. A porta pode ser alterada pela variável de ambiente `PORT`.

## Como rodar os testes

| Tipo | Comando | O que executa |
|---|---|---|
| Unidade | `./mvnw test` | Classes `*Test.java` em `unit` (Surefire, sem Spring) |
| Integração | `./mvnw verify -DskipUTs=true` | Classes `*IT.java` em `integration` (Failsafe, Spring + H2) |
| Unidade + integração | `./mvnw clean verify` | As duas acima, com cobertura em `target/site/jacoco/index.html` |
| Aceitação | `./mvnw -Pacceptance test -DbaseUrl=http://localhost:8080` | Cenários Gherkin contra a aplicação no ar |

Para rodar a aceitação, suba antes a aplicação:

```bash
./mvnw package -DskipTests
java -jar target/reserva-salas.jar
```

ou em container:

```bash
./mvnw package -DskipTests
docker build -t reserva-salas .
docker run -p 8080:8080 reserva-salas
```

O relatório do Cucumber fica em `target/cucumber/relatorio.html`.

## Pipeline de implantação

```mermaid
flowchart LR
    C([Commit na main]) --> B

    subgraph E1 [Etapa 1 - Commit]
        B[Build] --> U[Testes de unidade] --> I[Testes de integração] --> P[Empacotamento<br/>jar como artefato]
    end

    subgraph E2 [Etapa 2 - Teste de Aceitação]
        D[Build da imagem<br/>com o mesmo jar] --> K[Sobe o container] --> A[Cucumber + RestAssured] --> S[Push da imagem<br/>tag = SHA do commit]
    end

    subgraph E3 [Etapa 3 - Lançamento]
        T[Retag da imagem<br/>1.0.N e latest] --> H[Push no Docker Hub] --> M[Smoke test da<br/>imagem publicada]
    end

    P -- "promoção automática" --> D
    S -- "promoção automática" --> T
    M --> V([Usuários: docker run])
```

- Definição: [`semaphore.yml`](.semaphore/semaphore.yml), [`acceptance.yml`](.semaphore/acceptance.yml) e [`release.yml`](.semaphore/release.yml).
- **Build once:** o jar gerado na Etapa 1 é o mesmo testado na Etapa 2 e entregue na Etapa 3.
- Uma etapa só começa se a anterior passar, e as promoções automáticas só ocorrem na `main`.

## Implantação / Como usar a release

A entrega é a imagem publicada no Docker Hub: <https://hub.docker.com/r/italovitorinobs/reserva-salas>

```bash
# Última versão
docker run -p 8080:8080 italovitorinobs/reserva-salas:latest

# Versão específica
docker run -p 8080:8080 italovitorinobs/reserva-salas:1.0.1
```

Depois, acesse `http://localhost:8080/api/salas`. Os dados ficam em memória e são recriados a cada execução.

As imagens são versionadas como `1.0.<número do workflow>`; `latest` aponta para a mais recente.

## Documentação

- [Resumo técnico](docs/RESUMO_TECNICO.md)
- [Histórico de mudanças](CHANGELOG.md)
