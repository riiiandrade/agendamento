# Testes automatizados

## Regra geral
Todo código do projeto tem teste automatizado. O fluxo é sempre este:
1. Escreve o teste, que falha.
2. Escreve a classe mínima que faz o teste passar.
3. Refatora, mantendo os testes verdes.

## O que deve ser testado
- Cálculo de preço, com dias de semana, sábado, domingo e valor manual.
- Detecção de conflito de reserva, com períodos sobrepostos, encostados e separados.
- Bloqueio de datas: não permitir reserva em dia bloqueado.
- Saldo e status de pagamento: pago, pendente e sem informação.
- Resumo financeiro mensal.
- Cadastro de clientes: nome e telefone obrigatórios, CPF opcional.
- Agendamento de lembretes: horário de disparo no dia da entrada.
- Exportação de backup.

## Ferramentas
- Testes unitários para regras de negócio, sem Android.
- Testes de Room com banco em memória, para os DAOs.
- Testes de interface Compose para as telas principais.

## Front-end
Os testes do front-end seguem as mesmas regras dos testes do back-end.
