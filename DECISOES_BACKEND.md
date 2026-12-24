# Decisões do back-end

Complementa EXECUCAO_AGENTES.md, ARQUITETURA.md, PADROES_CODIGO.md e TESTES.md. Vale para o construtor, o verificador e o aprovador.

## Escopo
Back-end apenas: regras de negócio, dados (Room), lembretes, backup e acesso. As telas Compose e os ViewModels ficam com o front-end (FRONTEND_GEMINI.md). O back-end entrega serviços prontos para as telas consumirem (ver "Serviços para o front-end").

## Projeto
- Pacote raiz: `com.chacara.diarias`. minSdk 26 (usa `java.time` direto).
- Pacotes: `regras` (Kotlin puro, sem import de `android.*`, `androidx.*`), `dados` (Room e implementações dos repositórios; `dados.backup` para exportação), `lembretes`, `acesso`, `telas` (front-end), `composicao` (injeção manual).
- Testes JVM em `app/src/test`, testes Room/Android em `app/src/androidTest`.
- Comandos: `./gradlew testDebugUnitTest` e `./gradlew connectedDebugAndroidTest` (emulador `emulator-5554`).

## Tipos de valor (regras)
- `Valor`: dinheiro em centavos (`Long`), nunca `Double`. Soma, subtração, comparação, `ZERO`, `deReais("450.00")`. Não pode ser negativo.
- `Periodo(entrada: LocalDateTime, saida: LocalDateTime)`: saída deve ser depois da entrada.
  - `sobrepoe(outro)`: true se `entrada <= outro.saida && outro.entrada <= saida` (extremos inclusos). Encostado (saída de um == entrada do outro) **é** conflito. Com pelo menos 1 minuto de intervalo, não é.
  - Decisão de 23/12/2026, pedida pelo usuário; substitui a regra anterior, em que encostado não era conflito.
  - `diasOcupados()`: datas de `entrada.toLocalDate()` até a data de `saida` menos 1 nanossegundo, inclusive. Ex.: sex 14:00 → sáb 12:00 ocupa sex e sáb; sex 14:00 → sáb 00:00 ocupa só sex.
  - `diariasCobradas()`: datas de `entrada.toLocalDate()` até `saida.toLocalDate()` exclusive (contagem de pernoites, como hotel); se for o mesmo dia, uma diária na data da entrada. Ex.: 23/01 14:00 → 25/01 12:00 cobra 23 e 24; 23/01 09:00 → 23/01 18:00 cobra 23.
- `Nome`, `Telefone`, `Cpf`: encapsulam string. Nome e telefone não podem ser vazios (telefone com 10 ou 11 dígitos após remover máscara). CPF opcional; se informado, 11 dígitos e dígitos verificadores válidos.

## Preço
- `TabelaDePrecos(valorDiaDeSemana: Valor, valorFimDeSemana: Valor)`. Fim de semana = sábado e domingo.
- Interface `RegraDePreco { fun valorDe(periodo): Valor }`. Implementação `PrecoPorDiaria(tabela)` soma `diariasCobradas()` dia a dia.
- Valor manual prevalece: `PrecoManual(valor)` implementa a mesma interface (aberto/fechado, Liskov).
- Os dois valores da tabela ficam nas configurações (ver Preferências).

## Conflito e bloqueio
- `Reservas` (coleção de primeira classe): `temConflitoCom(periodo, ignorando: IdDaReserva?)` (o `ignorando` serve para edição), `doMes(YearMonth)`, `doDia(LocalDate)`, etc.
- `DatasBloqueadas` (coleção de primeira classe): `bloqueia(periodo)` = algum dia de `periodo.diasOcupados()` está bloqueado; `contem(data)`.
- Validação antes de salvar, como regras independentes (interface `ValidacaoDeReserva`, uma classe por regra): `SemConflitoComReservas`, `SemDiaBloqueado`. Resultado sem exceção para fluxo normal: tipo selado `ResultadoDaValidacao` (`Valida`, `ConflitoComReserva`, `DiaBloqueado`).
- Bloquear um dia que já tem reserva: não permitido (retorna resultado `DiaComReserva`).

## Exclusão de cliente
- `CadastroDeClientes.excluir(id)` só exclui cliente sem nenhuma reserva. Reservas passadas também impedem, para preservar o histórico e o resumo financeiro.
- Com reservas, a exclusão é recusada e nada é apagado: nem o cliente, nem as reservas (sem exclusão em cascata).
- Resultado sem exceção para fluxo normal: tipo selado `ResultadoDaExclusaoDeCliente` (`Excluido`, `ClienteComReservas`, `ClienteInexistente`).
- A regra fica no serviço; a chave estrangeira `onDelete = RESTRICT` continua no banco como segunda proteção.
- Decisão de 23/12/2026, pedida pelo usuário.

## Pagamento
- `StatusDePagamento`: `SEM_INFORMACAO` (recebido nulo), `PAGO` (recebido >= total), `PENDENTE` (recebido < total).
- `Reserva.saldo()`: total − recebido quando pendente; `Valor.ZERO` quando pago; nulo/ausente quando sem informação (não entra no saldo). `registrarPagamento(valor)` soma ao recebido (ou define se nulo) e devolve nova reserva (imutável).

## Resumo mensal
- Reserva pertence ao mês pela data de entrada.
- Total recebido = soma dos recebidos informados das reservas do mês.
- Saldo a receber = soma dos saldos das reservas pendentes do mês (sem informação fica fora).
- Dias alugados = quantidade de datas distintas de `diasOcupados()` de todas as reservas, contando apenas as que caem dentro do mês (mesmo que a reserva tenha entrado no mês anterior).
- Quantidade de reservas sem informação também é exposta, para a tela avisar.

## Lembrete
- Interface `AntecedenciaDoLembrete { fun horarioPara(entrada: LocalDateTime): LocalDateTime }`.
  - `NoDiaDaEntrada` (padrão): às 08:00 do dia da entrada; se a entrada for antes das 08:00, no próprio horário da entrada.
  - `HorasAntes(horas)`: entrada menos N horas (1 a 48).
- Não agendar se o horário já passou. Texto: nome do cliente e horário de entrada (ex.: "Mariana Silva entra hoje às 14:00").
- Android: `AlarmManager.setAndAllowWhileIdle` (sem permissão de alarme exato) + `BroadcastReceiver` que mostra a notificação (canal próprio). Reagendar todos os lembretes futuros no `BOOT_COMPLETED` e quando a antecedência mudar. Ao salvar, editar ou excluir reserva, o lembrete é agendado/atualizado/cancelado (id do alarme = id da reserva). Permissão `POST_NOTIFICATIONS` declarada no manifesto; pedir em tempo de execução é papel da tela.

## Backup
- `GeradorDeBackup` (regras, puro) gera um JSON versionado (`versao: 1`) com clientes, reservas (datas ISO-8601, valores em centavos) e datas bloqueadas, via kotlinx.serialization.
- `dados.backup`: grava o arquivo `backup-diarias-AAAA-MM-DD.json` no cache e devolve um `Intent` de compartilhamento (FileProvider) para o usuário escolher Google Drive, WhatsApp etc.
- O JSON também traz o `statusDePagamento` de cada reserva (informativo; na leitura é recalculado pelos valores) e as `configuracoes` (antecedência, bloqueio ao abrir e tabela de preços). Os dois campos são opcionais na leitura, por isso a versão continua 1 e os backups antigos ainda podem ser importados.
- Importação (decisão de 24/12/2026, pedida pelo usuário; antes ficava fora do escopo): `ImportadorDeBackup.importar(conteudo)` valida o arquivo inteiro antes de gravar e devolve `ResultadoDaImportacao`.
  - `LeitorDeBackup` recusa JSON inválido, campo desconhecido, outra versão, dado que o domínio não aceita, id repetido ou não positivo, data bloqueada repetida e reserva de cliente que não está no arquivo.
  - Conflito entre reservas não é motivo de recusa: reservas encostadas, salvas antes da regra de 23/12/2026, precisam poder voltar.
  - `RoomRestauradorDeDados` troca os dados em uma transação, mantendo os ids. As configurações ficam em SharedPreferences, fora da transação: são gravadas por último e devolvidas ao valor anterior se algo falhar.
  - Os lembretes antigos são cancelados e os novos agendados depois da troca. Falha nessa etapa não desfaz a importação.

## Acesso
- Preferência `bloqueioAoAbrir` (padrão: ativado).
- `acesso`: `AutenticadorDoAparelho` usando `BiometricPrompt` com `BIOMETRIC_STRONG or DEVICE_CREDENTIAL` (API 30+) e `BIOMETRIC_WEAK or DEVICE_CREDENTIAL` em API 26–29. Se o aparelho não tiver bloqueio configurado, libera o acesso. Regra pura `PoliticaDeAcesso` decide se precisa autenticar (preferência ativa e app não autenticado nesta sessão).

## Preferências
- Interface em `regras`, implementação com SharedPreferences em `dados`: valor do dia de semana, valor do fim de semana, antecedência do lembrete, bloqueio ao abrir. Interfaces pequenas por assunto.

## Relatório mensal
- Dias alugados = datas distintas de `diariasCobradas()` das reservas que começam no mês. Os pernoites que caem no mês seguinte contam no mês da entrada, junto com a reserva.
- O resumo financeiro não mudou: continua contando `diasOcupados()` dentro do mês.

## Mensagem padrão do WhatsApp
- O texto fica com as demais configurações, em SharedPreferences: não há tabela de configurações no banco, então não houve mudança de schema.
- O texto ainda não entra no arquivo de backup: importar um backup mantém o texto atual.

## Dados (Room)
- Tabelas conforme EXECUCAO_AGENTES.md seção 5: `clientes`, `reservas` (FK para clientes, `onDelete = RESTRICT`), `datas_bloqueadas` (data única).
- Datas: `dataHoraEntrada`/`dataHoraSaida` como `Long` epoch em milissegundos no fuso do aparelho; `data` bloqueada como `Long` epoch-day. Valores em centavos (`Long`, recebido nulo).
- DAOs com `Flow` para leitura e `suspend` para escrita. Repositórios implementam interfaces de `regras` e convertem entidade ↔ domínio (entidades Room nunca saem de `dados`).
- Busca de cliente por nome: `LIKE '%termo%'`, sem diferenciar maiúsculas, ordenado por nome.

## Serviços para o front-end (em `regras`, dependem só de interfaces)
- `CadastroDeClientes`: cadastrar, editar, excluir (só sem reservas), buscar por nome, reservas do cliente.
- `AgendamentoDeReservas`: sugerir valor (pela tabela), salvar nova, editar, excluir, registrar pagamento. Valida conflito e bloqueio; agenda o lembrete por interface `AgendadorDeLembretes`.
- `BloqueioDeDatas`: bloquear um ou mais dias com motivo, desbloquear.
- `CalendarioDoMes`: para cada dia do mês, situação `LIVRE`, `RESERVADO` ou `BLOQUEADO` (Flow).
- `ResumoFinanceiro`: resumo do mês (Flow).
- `composicao.ComposicaoDoApp`: cria Room, repositórios e serviços (injeção manual), instanciada na `Application`.
