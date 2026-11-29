# language: pt
Funcionalidade: Disponibilidade e desempenho
  Requisitos não funcionais do sistema

  Contexto:
    Dado que o sistema está no ar

  Cenário: A verificação de saúde responde rapidamente
    Quando o endpoint "/actuator/health" é consultado
    Então o sistema responde com o código 200
    E o tempo de resposta é menor que 2000 milissegundos

  Cenário: A listagem de salas responde rapidamente
    Quando o endpoint "/api/salas" é consultado
    Então o sistema responde com o código 200
    E o tempo de resposta é menor que 1000 milissegundos
