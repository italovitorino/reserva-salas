# language: pt
Funcionalidade: Reserva de salas
  Como usuário do sistema
  Quero reservar salas e cancelar reservas
  Para organizar minhas reuniões

  Contexto:
    Dado que o sistema está no ar
    E que existe uma sala com capacidade para 10 pessoas
    E que existe um usuário cadastrado

  Cenário: Reservar uma sala livre com sucesso
    Quando o usuário reserva a sala para amanhã das 10:00 às 11:00 com 5 participantes
    Então o sistema responde com o código 201
    E a reserva fica com o status "ATIVA"

  Cenário: Recusar uma reserva em horário já ocupado
    Dado que a sala já está reservada para amanhã das 10:00 às 12:00
    Quando o usuário reserva a sala para amanhã das 11:00 às 13:00 com 5 participantes
    Então o sistema responde com o código 409
    E a mensagem de erro menciona "RN07"

  Cenário: Aceitar uma reserva que começa quando a anterior termina
    Dado que a sala já está reservada para amanhã das 09:00 às 10:00
    Quando o usuário reserva a sala para amanhã das 10:00 às 11:00 com 5 participantes
    Então o sistema responde com o código 201

  Cenário: Cancelar uma reserva
    Dado que a sala já está reservada para amanhã das 14:00 às 15:00
    Quando o usuário cancela a reserva
    Então o sistema responde com o código 200
    E a reserva fica com o status "CANCELADA"
    E o horário de amanhã das 14:00 às 15:00 volta a ficar disponível
