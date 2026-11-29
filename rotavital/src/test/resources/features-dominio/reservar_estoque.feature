# language: pt
@HU08 @dominio
Funcionalidade: Reservar bolsas no agregado Estoque (dominio puro, sem Spring nem banco)
  Como Marcos, tecnico do banco de sangue de um hemocentro, de plantao
  Quero reservar, para o pedido de um hospital, as bolsas compativeis que vencem primeiro
  Para atender o pedido sem usar bolsa vencida e sem deixar uma bolsa mais antiga perder a validade

  Cenario: Reservar a bolsa compativel que vence primeiro
    Dado um pedido de 1 bolsa para receptor "A_POS"
    E no estoque uma bolsa "mais_nova" do tipo "A_POS" com validade em 10 dias
    E no estoque uma bolsa "vence_primeiro" do tipo "O_NEG" com validade em 2 dias
    Quando o Marcos solicita a reserva
    Entao a bolsa "vence_primeiro" fica "RESERVADA"
    E a bolsa "mais_nova" fica "DISPONIVEL"

  Cenario: Ignorar bolsa vencida mesmo que seja compativel
    Dado um pedido de 1 bolsa para receptor "A_POS"
    E no estoque uma bolsa "vencida" do tipo "O_NEG" com validade em -1 dias
    E no estoque uma bolsa "valida" do tipo "A_POS" com validade em 5 dias
    Quando o Marcos solicita a reserva
    Entao a bolsa "valida" fica "RESERVADA"
    E a bolsa "vencida" fica "DISPONIVEL"

  Cenario: Rejeitar quantidade insuficiente sem reservar parcialmente
    Dado um pedido de 2 bolsas para receptor "A_POS"
    E no estoque uma bolsa "unica" do tipo "O_NEG" com validade em 5 dias
    Quando o Marcos solicita a reserva
    Entao o estoque informa que sao necessarias 2 bolsas e ha 1
    E a bolsa "unica" fica "DISPONIVEL"

  Cenario: Rejeitar estoque incompativel
    Dado um pedido de 1 bolsa para receptor "O_NEG"
    E no estoque uma bolsa "incompativel" do tipo "AB_POS" com validade em 10 dias
    Quando o Marcos solicita a reserva
    Entao o estoque informa que sao necessarias 1 bolsas e ha 0
    E a bolsa "incompativel" fica "DISPONIVEL"
