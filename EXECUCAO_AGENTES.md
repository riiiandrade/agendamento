# Execução do projeto: app de diárias da chácara

Este arquivo reúne tudo o que os agentes precisam para construir o app. Basta entregá-lo ao Claude Code e pedir para executar.

---

## 1. Objetivo
App Android, uso pessoal, para agendar diárias de uma chácara (entrada e saída, pernoite ou um dia). Funciona offline, sem servidor e sem nuvem.

## 2. Tecnologias
- Kotlin
- Jetpack Compose (telas)
- Room sobre SQLite (dados)
- AlarmManager e NotificationManager (lembretes)
- BiometricPrompt (bloqueio do celular: digital ou senha do aparelho)
- Calendário: Compose puro ou biblioteca de calendário, a definir na construção

## 3. Requisitos funcionais
1. Clientes: nome e telefone obrigatórios, CPF opcional. Cadastro único, reaproveitado nas reservas, com busca por nome.
2. Reservas: data e hora de entrada e de saída informadas pelo usuário, valor total, valor recebido opcional. Pernoite termina no dia seguinte.
3. Preço: valor de dia de semana e valor de sábado e domingo. O app soma dia a dia. Valor informado manualmente prevalece.
4. Conflito: não aceitar reservas com períodos sobrepostos.
5. Bloqueio de datas: dias indisponíveis (uso próprio ou manutenção), em cor diferente no calendário, sem permitir reserva.
6. Calendário mensal como tela principal. Toque no dia abre o detalhe do dia.
7. Lembrete: notificação no dia da entrada, mesmo com o app fechado, com nome do cliente e horário. Antecedência configurável.
8. Backup: exportar dados para arquivo (Google Drive ou WhatsApp).
9. Resumo financeiro mensal: total recebido, saldo a receber, dias alugados. Valor recebido em branco aparece como "sem informação" e não entra no saldo.

## 4. Requisitos não funcionais
1. Offline, sem servidor.
2. Dados locais com Room.
3. Acesso pelo bloqueio do celular.
4. Android, Kotlin e Compose.
5. Uso pessoal, sem comercialização neste ano.

## 5. Modelo de dados

Tabela `clientes`: id (PK), nome (obrigatório), telefone (obrigatório), cpf (opcional).

Tabela `reservas`: id (PK), clienteId (FK para clientes), dataHoraEntrada, dataHoraSaida, valorTotal, valorRecebido (opcional).

Tabela `datas_bloqueadas`: id (PK), data, motivo (opcional).

Status de pagamento, derivado: valorRecebido vazio = "sem informação"; valorRecebido maior ou igual ao total = "pago"; menor = "pendente", com saldo.

## 6. Telas
1. Calendário mensal (principal): dias reservados e bloqueados em cores diferentes; menu para resumo e configurações.
2. Detalhe do dia: reservas do dia; opção de bloquear ou desbloquear.
3. Formulário de reserva: busca de cliente (ou cadastro na hora), entrada, saída, valor total (automático, editável), valor recebido opcional; erro se houver conflito ou dia bloqueado.
4. Detalhe da reserva: dados, status, editar, excluir, registrar pagamento.
5. Cadastro de cliente.
6. Lista de clientes com busca.
7. Resumo financeiro mensal.
8. Bloqueio de datas.
9. Configurações: antecedência do lembrete, backup, bloqueio do celular ao abrir.

## 7. Padrões de código (obrigatórios)

### SOLID
- S: cada classe e cada método faz uma coisa só.
- O: novas regras entram como novas classes, sem alterar as existentes.
- L: implementações substituem a interface sem quebrar o comportamento.
- I: interfaces pequenas e específicas.
- D: regras de negócio dependem de interfaces, não de Room ou de telas.

### Object Calisthenics (nove regras de Jeff Bay, 2008)
1. Um nível de indentação por método. Extraia blocos para métodos menores.
2. Não use `else`. Use retornos antecipados.
3. Encapsule primitivos e strings que tenham comportamento (ex.: `Valor`, `Cpf`).
4. Coleções de primeira classe (ex.: `Reservas` com `temConflitoCom(periodo)`).
5. Um ponto por linha. Nada de encadeamentos longos.
6. Nomes sem abreviações.
7. Entidades pequenas.
8. Poucas variáveis de instância por classe.
9. Evite getters, setters e propriedades públicas quando possível. Prefira `reserva.marcarComoPaga()`.

Aplicação: rígido em código novo e regras de negócio. Nas telas Compose pode ser relaxado quando o framework exigir.

### Nomes e pacotes
- Nomes descritivos em classes, métodos, atributos e pacotes.
- Pacotes: `telas`, `regras`, `dados`, `lembretes`, `acesso`.
- Telas não contêm regra de negócio.

## 8. Testes (obrigatórios)
- Todo código tem teste automatizado.
- Ordem: escrever o teste primeiro, vê-lo falhar, depois escrever a classe mínima que o faz passar, depois refatorar.
- Cobrir: cálculo de preço (dia de semana, sábado, domingo, valor manual); conflito (sobreposto, encostado, separado); bloqueio de datas; saldo e status; resumo mensal; cadastro de cliente; horário do lembrete; exportação de backup.
- Regras de negócio: testes unitários, sem Android.
- DAOs: testes de Room com banco em memória.
- Telas: testes de interface Compose.
- Front-end segue as mesmas regras.

## 9. Agentes e modelos

| Papel | Modelo | Função |
|---|---|---|
| Orquestração do back-end | Opus 5.6 (Claude Code) | Coordena construtor e verificador |
| Agente construtor | Sonnet 5.6 (Claude Code) | Escreve o código, seguindo a seção 7 |
| Agente verificador | (o mesmo fluxo de execução) | Escreve e roda os testes da seção 8; reporta falhas |
| Agente aprovador | Opus 5.6 | Revisa e aprova antes de entrar no código final |
| Orquestração do front-end | Gemini Neon | Estrutura das telas, ordem de construção, aprovação |
| Construção do front-end | Gemini Helium | Código Compose das telas, como subagente |

Regra: nada entra no código final sem aprovação do agente aprovador.

## 10. Skills
- padroes-codigo: aplicar SOLID e Object Calisthenics em todo código novo.
- testes-primeiro: teste antes da classe.
- regras-de-preco: cálculo dia a dia, fim de semana = sábado e domingo.
- conflito-de-reserva: checar sobreposição com reservas e dias bloqueados antes de salvar.
- calendario-compose: calendário mensal com cores para reservas e bloqueios.

## 11. Ordem de execução sugerida
1. Criar projeto Android com Kotlin, Compose e Room.
2. Escrever testes das regras (preço, conflito, bloqueio, saldo, resumo).
3. Implementar as classes de regras até os testes passarem.
4. Implementar Room: entidades, DAOs e banco.
5. Implementar cadastro de clientes e reservas, com testes.
6. Implementar calendário e telas, com testes de interface.
7. Implementar lembretes, backup, resumo financeiro e bloqueio do celular.
8. Aprovação final pelo agente aprovador.

## 12. Pendências
- Nenhuma em aberto. Se surgir dúvida durante a construção, o agente deve parar e perguntar antes de decidir.

## 13. Controle de versão (commit por funcionalidade)
- Antes de tudo: inicializar o repositório Git na raiz do projeto (`git init`), com o `.gitignore` já presente.
- Só o agente aprovador faz commit, e só depois de confirmar que a funcionalidade funciona e passou em todos os testes.
- Formato da mensagem: `feat: <nome da funcionalidade>`, um commit por funcionalidade.
- Nunca commitar com testes falhando, nem arquivos ignorados pelo `.gitignore`.
