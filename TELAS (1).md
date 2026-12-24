# Telas e interações

Este documento serve de base para gerar as imagens das telas.

## 1. Agendamentos (tela principal)
- Cabeçalho com mês e ano, com setas para trocar de mês.
- Grade de dias da semana e dias do mês.
- Dias com reserva: marcados em uma cor.
- Dias bloqueados: marcados em outra cor, com ícone de bloqueio.
- Toque em um dia: abre o detalhe do dia.
- Botão flutuante: nova reserva.
- Acesso ao resumo financeiro e às configurações pelo menu.

## 2. Detalhe do dia
- Data no topo.
- Lista das reservas do dia: nome do cliente, horário de entrada e saída, status de pagamento.
- Se o dia estiver bloqueado: aviso e opção de desbloquear.
- Botões: nova reserva e bloquear o dia.

## 3. Formulário de reserva
- Campo de busca por nome do cliente. Se encontrar, preenche telefone e CPF.
- Se não encontrar: botão para cadastrar cliente novo na hora (nome e telefone obrigatórios, CPF opcional).
- Data e hora de entrada.
- Data e hora de saída.
- Valor total, calculado automaticamente, com opção de editar.
- Valor recebido, opcional.
- Mensagem de erro se o período conflitar com outra reserva ou com dia bloqueado.
- Botões: salvar e cancelar.

## 4. Detalhe da reserva
- Nome, telefone e CPF do cliente.
- Entrada e saída.
- Valor total, valor recebido e status: pago, pendente ou sem informação.
- Botões: editar, excluir e registrar pagamento.

## 5. Cadastro de cliente
- Nome (obrigatório).
- Telefone (obrigatório).
- CPF (opcional).
- Botões: salvar e cancelar.

## 6. Lista de clientes
- Campo de busca por nome.
- Lista de clientes cadastrados.
- Toque em um cliente: abre a ficha com as reservas dele.

## 7. Resumo financeiro
- Seletor de mês.
- Total recebido no mês.
- Saldo a receber no mês.
- Dias alugados no mês.
- Lista das reservas do mês, com status de cada uma.

## 8. Bloqueio de datas
- Calendário para escolher um ou mais dias.
- Campo opcional de motivo: uso próprio ou manutenção.
- Botões: bloquear e cancelar.

## 9. Configurações
- Antecedência do lembrete: padrão no dia da entrada, com opção de horas antes.
- Backup: botão para exportar os dados para arquivo.
- Acesso: ativar ou desativar o bloqueio do celular ao abrir o app.

## Fluxos principais
- **Nova reserva:** Agendamentos > novo > busca cliente (ou cadastra) > datas > valores > salvar.
- **Conferir um dia:** Agendamentos > toque no dia > lista de reservas.
- **Bloquear datas:** Configurações ou Agendamentos > bloqueio > escolher dias > salvar.
- **Fechar o mês:** menu > resumo financeiro > escolher mês.
- **Backup:** configurações > exportar > escolher onde guardar.
