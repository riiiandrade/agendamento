# Contrato do back-end para o front-end

Tudo em `com.chacara.diarias`. Telas só chamam serviços e mostram dados: nenhuma regra (conflito, preço, saldo, formato de valor) pode ficar em tela ou ViewModel.

## Como obter a composição
```kotlin
val composicao = (application as AplicacaoDiarias).composicao   // com.chacara.diarias.composicao
```
`AplicacaoDiarias` já está no manifesto. Os serviços abaixo são propriedades de `ComposicaoDoApp`. Funções `suspend` rodam em coroutine (ex.: `viewModelScope`); `Flow` emite de novo a cada mudança no banco.

## Serviços (pacote `regras.servicos`)
**`cadastroDeClientes: CadastroDeClientes`**
- `suspend cadastrar(nome: String, telefone: String, cpf: String?): ResultadoDoCadastro`
- `suspend editar(id: IdDoCliente, nome, telefone, cpf?): ResultadoDoCadastro`
- `suspend excluir(id: IdDoCliente): ResultadoDaExclusaoDeCliente` (só exclui cliente sem nenhuma reserva, passada ou futura; quando recusa, nada é apagado)
- `buscarPorNome(termo: String): Flow<Clientes>` (termo vazio lista todos, ordem por nome)
- `reservasDoCliente(id: IdDoCliente): Flow<Reservas>`
- `ResultadoDoCadastro` (selado): `Cadastrado(id)`, `DadosInvalidos(motivo: String)` (texto pronto para exibir), `ClienteInexistente`.
- `ResultadoDaExclusaoDeCliente` (selado): `Excluido`, `ClienteComReservas`, `ClienteInexistente`.

**`agendamentoDeReservas: AgendamentoDeReservas`**
- `suspend sugerirValor(periodo: Periodo): Valor` (tabela de preços x diárias cobradas)
- `suspend salvar(reserva: Reserva): ResultadoDoAgendamento` (nova: `Reserva.nova(idDoCliente, periodo, total, recebido?)`; edição: `reserva.comPeriodoEValores(periodo, total, recebido?)`)
- `suspend excluir(id: IdDaReserva)`
- `suspend registrarPagamento(id: IdDaReserva, valor: Valor): ResultadoDoAgendamento` (soma ao recebido)
- `suspend reagendarLembretes()`
- `ResultadoDoAgendamento` (selado): `Salva(id)`, `Recusada(motivo: ResultadoDaValidacao)`, `ReservaInexistente`.
- `ResultadoDaValidacao` (selado, `ehValida()`): `Valida`, `ConflitoComReserva`, `DiaBloqueado`, `DiaComReserva`.

**`bloqueioDeDatas: BloqueioDeDatas`**
- `observar(): Flow<DatasBloqueadas>`; `DatasBloqueadas.paraExibicao(): List<DataBloqueada>` (`data`, `motivo?`)
- `suspend bloquear(datas: List<LocalDate>, motivo: String?): ResultadoDaValidacao` (tudo ou nada; `DiaComReserva` se algum dia tem reserva)
- `suspend desbloquear(data: LocalDate)`

**`calendarioDoMes: CalendarioDoMes`**
- `observar(mes: YearMonth): Flow<DiasDoMes>`; `DiasDoMes.situacaoDe(data): SituacaoDoDia` e `paraExibicao(): Map<LocalDate, SituacaoDoDia>`
- `SituacaoDoDia`: `LIVRE`, `RESERVADO`, `BLOQUEADO` (reserva prevalece sobre bloqueio).

**`resumoFinanceiro: ResumoFinanceiro`**
- `observar(mes: YearMonth): Flow<ResumoDoMes>` com `totalRecebido: Valor`, `saldoAReceber: Valor`, `diasAlugados: Int`, `reservasSemInformacao: Int` (mostre o aviso quando > 0).

**`historicoDeReservas: HistoricoDeReservas`**
- `suspend historicoDoCliente(id: IdDoCliente): ResultadoDoHistorico` (selado): `HistoricoEncontrado(historico: HistoricoDoCliente)`, `ClienteInexistente`
- `HistoricoDoCliente`: `reservas: List<ReservaDoHistorico>` (da entrada mais recente para a mais antiga), `totalPago: Valor`, `totalEmAberto: Valor`. Sem reservas: lista vazia e totais zerados.
- `ReservaDoHistorico`: `entrada`, `saida` (`LocalDateTime`), `valorTotal: Valor`, `valorRecebido: Valor?`, `saldoAReceber: Valor?`, `status: StatusDePagamento`. Com `SEM_INFORMACAO`, recebido e saldo são nulos e ficam fora dos totais.

**`relatorioMensal: RelatorioMensal`**
- `suspend dadosDoRelatorioMensal(mes: Int, ano: Int): ResultadoDoRelatorioMensal` (selado): `RelatorioGerado(dados: DadosDoRelatorioMensal)`, `MesInvalido` (mês fora de 1 a 12)
- `DadosDoRelatorioMensal`: `reservas: List<ReservaDoRelatorio>` (só as que começam no mês, em ordem de entrada), `totalRecebido: Valor`, `totalAReceber: Valor`, `quantidadeDeDiasAlugados: Int`. Mês sem reservas: lista vazia e totais zerados.
- `ReservaDoRelatorio`: `cliente: DadosDoCliente`, `entrada`, `saida` (`LocalDateTime`), `valorTotal: Valor`, `valorRecebido: Valor?`, `saldoAReceber: Valor?`, `status: StatusDePagamento`. Com `SEM_INFORMACAO`, recebido e saldo são nulos e ficam fora dos totais.
- `quantidadeDeDiasAlugados` conta pernoites e pode diferir de `ResumoDoMes.diasAlugados`, que conta dias ocupados (inclui o dia da saída).

**`reservasDoWidget: ReservasDoWidget`**
- `suspend proximaReservaParaWidget(agora: LocalDateTime): ReservaParaWidget?`. Devolve a reserva em andamento; sem ela, a de entrada mais próxima, igual ou posterior a `agora`. Nulo quando não há nenhuma (não é erro).
- `ReservaParaWidget` (funções, não propriedades): `nomeDoCliente(): String`, `entrada()`, `saida()` (`LocalDateTime`), `estaEmAndamento(): Boolean`. Não traz valores de dinheiro.
- `estaEmAndamento()` é verdadeiro na reserva atual: começou antes de `agora` e ainda não terminou. O horário da saída ainda conta. Uma reserva que começa exatamente em `agora` é a próxima, com `estaEmAndamento()` falso.
- Reservas excluídas (o app não tem status de cancelada) ou sem cliente não aparecem.

**`mensagemPadraoDoWhatsApp: MensagemPadraoDoWhatsApp`**
- `suspend lerMensagemPadraoDoWhatsApp(): String` (sem nada salvo, devolve o texto padrão)
- `suspend salvarMensagemPadraoDoWhatsApp(texto: String): ResultadoDaMensagemPadrao` (selado): `MensagemSalva`, `TextoVazio` (vazio ou só espaços; o texto anterior foi mantido)
- `preencherMensagemPadraoDoWhatsApp(reserva: Reserva, cliente: Cliente, texto: String): String` (não é `suspend`; `cliente` é o dono da reserva). Troca `{nome}`, `{entrada}` e `{saida}`; datas em `dd/MM/yyyy HH:mm`. Qualquer outro marcador fica como está.

## Dados para exibição
- `Cliente.paraExibicao(): DadosDoCliente(id, nome, telefone, cpf?)` (telefone e CPF já formatados). `Clientes` e `Reservas` são iteráveis (`for`/`map`), com `quantidade()`, `buscar(id)`.
- `Reserva.paraExibicao(): DadosDaReserva(id, idDoCliente, periodo, valorTotal, valorRecebido?, status, saldo?)`. `status`: `StatusDePagamento.SEM_INFORMACAO`, `PAGO`, `PENDENTE`. `saldo` é nulo quando sem informação.
- `Valor.emTextoDeReais(): String` devolve "900,00" (sem "R$" e sem separador de milhar; a tela coloca o "R$"). `Valor.emCentavos(): Long`. Soma e subtração por operadores; `Valor.ZERO`.
- Nome do cliente de uma reserva: `repositorioDeClientes.buscarPorId(id)` (suspend; `Cliente.paraExibicao().nome`) ou a lista de `buscarPorNome("")`.
- Preferências: `preferenciaDeTabelaDePrecos`, `preferenciaDeAntecedencia`, `preferenciaDeBloqueioAoAbrir`, cada uma com `observar(): Flow<...>` e `suspend salvar(...)`. Tabela: `TabelaDePrecos(valorDiaDeSemana, valorFimDeSemana)`. Antecedência: `NoDiaDaEntrada` ou `HorasAntes(1..48)`.

## Regras que as telas devem conhecer (não reimplementar)
- Conflito: extremos contam. Uma reserva que começa exatamente quando outra termina É conflito (`ConflitoComReserva`); só há folga com pelo menos 1 minuto de intervalo. Na edição, a própria reserva é ignorada.
- Dia bloqueado: se qualquer dia ocupado pelo período estiver bloqueado, a reserva é recusada (`DiaBloqueado`). Dia ocupado vai da data de entrada até a data da saída menos 1 nanossegundo (sex 14:00 a sáb 00:00 ocupa só sexta).
- Preço: conta pernoites (data de entrada até a data de saída, exclusive; no mesmo dia, uma diária). Sábado e domingo usam o valor de fim de semana. O valor digitado manualmente prevalece: a tela só pré-preenche com `sugerirValor`.
- Datas no formulário: `Periodo(entrada: LocalDateTime, saida: LocalDateTime)`; a saída deve ser depois da entrada (senão `IllegalArgumentException`, valide antes de construir).
- `Valor.deReais("450.00")` aceita ponto OU vírgula decimal ("450,50"), mas NÃO aceita separador de milhar ("1.200,00" falha com `IllegalArgumentException`). Mande só dígitos e um separador decimal; capture a exceção.

## Backup
```kotlin
val intent = composicao.exportadorDeBackup.exportar()   // suspend; devolve o seletor de compartilhamento
startActivity(intent)
```
Grava `backup-diarias-AAAA-MM-DD.json` no cache e compartilha por FileProvider. O arquivo traz clientes, reservas (com `clienteId`, valor total, valor recebido e status de pagamento), datas bloqueadas e configurações.

**`importadorDeBackup: ImportadorDeBackup`**
```kotlin
val resultado = composicao.importadorDeBackup.importar(conteudo)   // suspend; conteudo: String, o texto do arquivo
```
- `ResultadoDaImportacao` (selado): `Importado`, `ArquivoInvalido` (não é um backup do app ou está corrompido), `VersaoNaoSuportada`, `FalhaAoRestaurar`.
- Substitui **todos** os dados atuais, tudo ou nada: em qualquer resultado diferente de `Importado`, nada mudou. A tela deve pedir confirmação antes de chamar.
- A tela lê o arquivo escolhido e passa só o texto. Erro ao ler o arquivo é da tela.
- Os lembretes são refeitos sozinhos. Backup antigo, sem configurações, mantém as configurações atuais.

## Lembretes e notificações
- Salvar, editar e excluir reserva já agendam, atualizam e cancelam o lembrete sozinhos. Após o reinício do aparelho, `ReceptorDeReinicializacao` reagenda tudo.
- A tela deve pedir `Manifest.permission.POST_NOTIFICATIONS` (API 33+) em tempo de execução (ex.: `ActivityResultContracts.RequestPermission`). Sem a permissão, o lembrete não aparece, mas nada quebra.
- Ao salvar uma nova antecedência (`preferenciaDeAntecedencia.salvar(...)`), chame `agendamentoDeReservas.reagendarLembretes()` em seguida.

## Bloqueio ao abrir (biometria / senha do aparelho)
- `MainActivity` precisa estender `androidx.fragment.app.FragmentActivity` (hoje estende `ComponentActivity`; o BiometricPrompt exige isso).
- Fluxo ao abrir:
```kotlin
val politica = composicao.politicaDeAcesso()                         // suspend; lê a preferência
val sessao = composicao.sessaoDeAcesso                               // em memória, vale até o processo morrer
if (politica.precisaAutenticar(sessao.estaAutenticada())) {
    AutenticadorDoAparelho(this).autenticar(
        aoLiberar = { sessao.marcarComoAutenticada() /* mostrar o app */ },
        aoFalhar = { /* manter a tela de bloqueio com botão "tentar de novo" */ },
    )
}
```
- Aparelho sem bloqueio configurado: `aoLiberar` é chamado direto. Cancelar ou errar o prompt chama `aoFalhar`.
- A preferência é `preferenciaDeBloqueioAoAbrir` (padrão: ativado).

## Testes
Para testes de tela, `ComposicaoDoApp(contexto, bancoEmMemoria, sharedPreferences, zona, relogio)` aceita banco, preferências e relógio trocados.
