# App de agendamento de diárias (chácara)

## Visão geral
Aplicativo Android para agendar reservas de diárias de uma chácara, com entrada e saída, pernoite ou uso de um dia só. Uso pessoal, sem previsão de comercialização neste ano. Funciona totalmente offline, sem servidor e sem nuvem.

## Tecnologias
- **Linguagem:** Kotlin
- **Interface:** Jetpack Compose
- **Dados locais:** Room sobre SQLite
- **Lembretes:** AlarmManager e NotificationManager
- **Acesso protegido:** BiometricPrompt, usando o bloqueio do próprio celular (digital ou senha do aparelho)
- **Calendário:** Compose puro ou biblioteca de calendário, a definir na construção

## Requisitos funcionais
1. **Cadastro de clientes:** nome e telefone obrigatórios, CPF opcional. Cada cliente é cadastrado uma vez e reaproveitado nas reservas, com busca por nome.
2. **Reservas:** data e hora de entrada e de saída informadas pelo usuário, valor total e valor recebido opcional. Pernoite termina no dia seguinte; uso de um dia começa e termina no mesmo dia.
3. **Cálculo de preço:** um valor para dias de semana e outro para sábado e domingo. O app soma o valor dia a dia. O valor informado manualmente prevalece.
4. **Bloqueio de conflitos:** o app não aceita reservas com períodos sobrepostos.
5. **Bloqueio de datas:** o usuário marca dias indisponíveis (uso próprio ou manutenção). Dias bloqueados aparecem em outra cor no calendário e não podem ser reservados.
6. **Calendário mensal:** tela principal, com dias reservados e bloqueados marcados. Toque no dia para ver ou criar reservas.
7. **Lembrete:** notificação no celular, mesmo com o app fechado, com nome do cliente e horário de entrada. Sai no dia da entrada, com antecedência configurável no app.
8. **Backup:** exportação dos dados para arquivo, para guardar no Google Drive ou enviar por WhatsApp.
9. **Resumo financeiro mensal:** total recebido, saldo a receber e quantidade de dias alugados. Reservas com valor recebido em branco aparecem como "sem informação" e não entram no saldo.

## Requisitos não funcionais
1. Funcionamento offline, sem servidor e sem nuvem.
2. Armazenamento local com Room sobre SQLite.
3. Acesso protegido pelo bloqueio do próprio celular.
4. Plataforma: Android, com Kotlin e Jetpack Compose.
5. Uso pessoal, sem previsão de comercialização neste ano.

## Modelo de dados

### Tabela `clientes`
| Campo | Tipo | Obrigatório |
|---|---|---|
| id | Long (PK) | sim |
| nome | String | sim |
| telefone | String | sim |
| cpf | String | não |

### Tabela `reservas`
| Campo | Tipo | Observação |
|---|---|---|
| id | Long (PK) | |
| clienteId | Long (FK para clientes) | |
| dataHoraEntrada | Long (epoch) | informada pelo usuário |
| dataHoraSaida | Long (epoch) | informada pelo usuário |
| valorTotal | Decimal | calculado ou informado manualmente |
| valorRecebido | Decimal? | opcional |

### Tabela `datas_bloqueadas`
| Campo | Tipo | Observação |
|---|---|---|
| id | Long (PK) | |
| data | Long (epoch) | dia bloqueado |
| motivo | String? | opcional: uso próprio, manutenção |

## Divisão de agentes e modelos
- **Orquestração do back-end (regras e dados no app):** Opus 5.6, via Claude Code.
- **Escrita do código do app:** Sonnet 5.6, via Claude Code.
- **Agente construtor:** escreve o código, seguindo PADROES_CODIGO.md.
- **Agente verificador:** escreve e roda os testes, seguindo TESTES.md.
- **Agente aprovador (Opus 5.6):** revisa e aprova o que vai para o código final.
- **Front-end:** Gemini Neon orquestra (planejamento e aprovação das telas) e Gemini Helium constrói o código, como subagente. Regras em FRONTEND_GEMINI.md.

Observação: como o app é offline, a camada de back-end é a de regras de negócio e dados dentro do próprio app, com Room. Um servidor só entra se um dia for preciso sincronizar entre aparelhos.

## Arquivos do projeto
- PLANEJAMENTO.md: este arquivo.
- PADROES_CODIGO.md: SOLID e Object Calisthenics.
- TESTES.md: regras de teste automatizado.
- AGENTES.md: descrição dos agentes.
- SKILLS.md: skills do projeto.
- FRONTEND_GEMINI.md: regras do front-end.
- TELAS.md: telas e interações, para geração de imagens.
