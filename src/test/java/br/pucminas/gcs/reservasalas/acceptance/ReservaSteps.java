package br.pucminas.gcs.reservasalas.acceptance;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.E;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/** Passos dos cenários. O Cucumber cria uma nova instância a cada cenário. */
public class ReservaSteps {

    private static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:8080");
    private static final String HORA = "(\\d{2}:\\d{2})";

    private final String sufixo = UUID.randomUUID().toString().substring(0, 8);
    private final LocalDate amanha = LocalDate.now(ZoneId.of("America/Sao_Paulo")).plusDays(1);

    private long salaId;
    private long usuarioId;
    private long reservaId;
    private Response resposta;

    @Dado("que o sistema está no ar")
    public void sistemaNoAr() {
        requisicao().get("/actuator/health").then().statusCode(200);
    }

    @E("que existe uma sala com capacidade para {int} pessoas")
    public void existeSala(int capacidade) {
        salaId = criar("/api/salas", Map.of("nome", "Sala " + sufixo, "capacidade", capacidade));
    }

    @E("que existe um usuário cadastrado")
    public void existeUsuario() {
        usuarioId = criar("/api/usuarios", Map.of("nome", "Usuário " + sufixo, "email", sufixo + "@aceitacao.br"));
    }

    @Dado("^que a sala já está reservada para amanhã das " + HORA + " às " + HORA + "$")
    public void salaJaReservada(String inicio, String fim) {
        Response reserva = reservar(inicio, fim, 2);
        assertThat(reserva.statusCode()).isEqualTo(201);
        reservaId = reserva.jsonPath().getLong("id");
    }

    @Quando("^o usuário reserva a sala para amanhã das " + HORA + " às " + HORA + " com (\\d+) participantes$")
    public void usuarioReserva(String inicio, String fim, int participantes) {
        resposta = reservar(inicio, fim, participantes);
    }

    @Quando("o usuário cancela a reserva")
    public void usuarioCancela() {
        resposta = requisicao().patch("/api/reservas/{id}/cancelar", reservaId);
    }

    @Quando("o endpoint {string} é consultado")
    public void endpointConsultado(String caminho) {
        resposta = requisicao().get(caminho);
    }

    @Então("o sistema responde com o código {int}")
    public void respondeComCodigo(int codigo) {
        assertThat(resposta.statusCode()).as(resposta.asString()).isEqualTo(codigo);
    }

    @E("a reserva fica com o status {string}")
    public void reservaComStatus(String status) {
        long id = resposta.jsonPath().getLong("id");
        assertThat(requisicao().get("/api/reservas/{id}", id).jsonPath().getString("status")).isEqualTo(status);
    }

    @E("a mensagem de erro menciona {string}")
    public void mensagemMenciona(String trecho) {
        assertThat(resposta.jsonPath().getString("mensagem")).contains(trecho);
    }

    @E("^o horário de amanhã das " + HORA + " às " + HORA + " volta a ficar disponível$")
    public void horarioDisponivel(String inicio, String fim) {
        assertThat(reservar(inicio, fim, 2).statusCode()).isEqualTo(201);
    }

    @E("o tempo de resposta é menor que {long} milissegundos")
    public void tempoMenorQue(long limite) {
        assertThat(resposta.timeIn(TimeUnit.MILLISECONDS)).isLessThan(limite);
    }

    private Response reservar(String inicio, String fim, int participantes) {
        return requisicao().body(Map.of(
                "salaId", salaId,
                "usuarioId", usuarioId,
                "inicio", amanha.atTime(LocalTime.parse(inicio)).toString(),
                "fim", amanha.atTime(LocalTime.parse(fim)).toString(),
                "participantes", participantes)).post("/api/reservas");
    }

    private long criar(String caminho, Map<String, Object> corpo) {
        Response criado = requisicao().body(corpo).post(caminho);
        assertThat(criado.statusCode()).as(criado.asString()).isEqualTo(201);
        return criado.jsonPath().getLong("id");
    }

    private RequestSpecification requisicao() {
        return given().baseUri(BASE_URL).contentType(ContentType.JSON);
    }
}
