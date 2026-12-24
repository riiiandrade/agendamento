# Exceções de calistenia

## Finalidade

Este arquivo registra cada ponto do código que não cumpre uma das nove regras de Object Calisthenics de PADROES_CODIGO.md, com o motivo e quem aprovou. Os testes em `app/src/test/java/com/chacara/diarias/qualidade` comparam o registro com o código e falham quando os dois não batem.

## Regras de uso

- Uma exceção só existe quando a regra não pode ser cumprida sem quebrar o Room, o Compose, o Android ou um teste existente. Ninguém cria exceção para evitar uma correção fácil.
- Fora do domínio, o agente aprovador (Opus) pode aprovar, com registro aqui.
- No domínio (neste projeto, a pasta `regras/`), só o usuário aprova. Sem a confirmação dele, a situação fica `pendente` e o código não muda.
- O trecho que quebra a regra leva o comentário `// EXC-nnn`, na mesma linha da violação ou na linha que declara a classe. Código que não quebra regra não leva o comentário.
- Para criar uma exceção, copie MODELO_EXCECAO.md, use o próximo número livre e preencha todos os campos. Números não são reaproveitados.
- Na data de revisão, confira se o motivo ainda vale. Se não valer, corrija o código e apague a exceção e o comentário.

As regras: 1. um nível de indentação; 2. sem `else`; 3. valores com regra em classe própria; 4. coleções de primeira classe; 5. um ponto por linha; 6. sem abreviações e nomes na convenção; 7. classes e métodos pequenos; 8. no máximo duas variáveis de instância; 9. sem getters, setters ou propriedades expostas.

## EXC-001: ConteudoDoBackup

- **Regra violada:** 8, 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/backup/ConteudoDoBackup.kt`, classe `ConteudoDoBackup`
- **Motivo técnico:** Reúne tudo o que o backup guarda. Os testes existentes (GeradorDeBackupTest, LeitorDeBackupTest e ImportacaoDeBackupTest) constroem a classe com os quatro argumentos e leem cada propriedade, e a camada de dados grava uma tabela por propriedade.
- **Alternativas consideradas:** Dividir em dois grupos de duas variáveis (descartada: os testes existentes leem as propriedades direto). Dar à classe um método que grava a si mesma (descartada: o domínio passaria a conhecer o Room).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-002: DadosDoBackup

- **Regra violada:** 4, 8, 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/backup/DadosDoBackup.kt`, classe `DadosDoBackup`
- **Motivo técnico:** A classe é serializada pelo kotlinx.serialization, que gera uma chave do JSON para cada propriedade do construtor. As seis propriedades são o formato versão 1 do arquivo. As listas ficam ao lado dos outros campos (regra 4) porque cada uma é uma chave do mesmo objeto JSON.
- **Alternativas consideradas:** Agrupar os campos em classes de duas variáveis (descartada: muda o formato do arquivo e impede a leitura de backups antigos). Escrever um serializador à mão (descartada: repete a lista de campos e só esconde a violação).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-003: ClienteDoBackup

- **Regra violada:** 8, 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/backup/DadosDoBackup.kt`, classe `ClienteDoBackup`
- **Motivo técnico:** A classe é serializada pelo kotlinx.serialization, que gera uma chave do JSON para cada propriedade do construtor. É o formato de cada cliente no arquivo.
- **Alternativas consideradas:** Agrupar os campos em classes de duas variáveis (descartada: muda o formato do arquivo e impede a leitura de backups antigos). Escrever um serializador à mão (descartada: repete a lista de campos e só esconde a violação).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-004: ReservaDoBackup

- **Regra violada:** 8, 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/backup/DadosDoBackup.kt`, classe `ReservaDoBackup`
- **Motivo técnico:** A classe é serializada pelo kotlinx.serialization, que gera uma chave do JSON para cada propriedade do construtor. É o formato de cada reserva no arquivo.
- **Alternativas consideradas:** Agrupar os campos em classes de duas variáveis (descartada: muda o formato do arquivo e impede a leitura de backups antigos). Escrever um serializador à mão (descartada: repete a lista de campos e só esconde a violação).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-005: DataBloqueadaDoBackup

- **Regra violada:** 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/backup/DadosDoBackup.kt`, classe `DataBloqueadaDoBackup`
- **Motivo técnico:** A classe é serializada pelo kotlinx.serialization, que gera uma chave do JSON para cada propriedade do construtor. É o formato de cada data bloqueada no arquivo.
- **Alternativas consideradas:** Agrupar os campos em classes de duas variáveis (descartada: muda o formato do arquivo e impede a leitura de backups antigos). Escrever um serializador à mão (descartada: repete a lista de campos e só esconde a violação).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-006: ConfiguracoesDoBackup

- **Regra violada:** 8, 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/backup/DadosDoBackup.kt`, classe `ConfiguracoesDoBackup`
- **Motivo técnico:** A classe é serializada pelo kotlinx.serialization, que gera uma chave do JSON para cada propriedade do construtor. É o formato das configurações no arquivo.
- **Alternativas consideradas:** Agrupar os campos em classes de duas variáveis (descartada: muda o formato do arquivo e impede a leitura de backups antigos). Escrever um serializador à mão (descartada: repete a lista de campos e só esconde a violação).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-007: Lido

- **Regra violada:** 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/backup/LeituraDoBackup.kt`, classe `Lido`
- **Motivo técnico:** Resultado selado que carrega o dado para quem chamou; a propriedade é lida em ImportadorDeBackup e no teste existente LeitorDeBackupTest.
- **Alternativas consideradas:** Trocar a propriedade por um método ou por uma função de retorno (descartadas: quebram quem já lê a propriedade nas telas ou nos testes existentes).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-008: DataBloqueada

- **Regra violada:** 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/bloqueio/DataBloqueada.kt`, classe `DataBloqueada`
- **Motivo técnico:** A data e o motivo são lidos pela tela de bloqueio, pelo detalhe do dia, pelo conversor do Room e por testes existentes.
- **Alternativas consideradas:** Agrupar os campos em classes menores ou trocar as propriedades por métodos (descartadas: exigem mudar telas ou testes existentes, o que não é permitido).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-009: IdDoCliente

- **Regra violada:** 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/clientes/Cliente.kt`, classe `IdDoCliente`
- **Motivo técnico:** O número é a chave usada nas consultas do Room e comparada por testes existentes.
- **Alternativas consideradas:** Expor só um método emNumero() (descartada: os testes existentes e os ViewModels leem a propriedade valor).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-010: DadosDoCliente

- **Regra violada:** 8, 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/clientes/Cliente.kt`, classe `DadosDoCliente`
- **Motivo técnico:** Objeto só de leitura, montado campo a campo e lido pelo nome em telas, ViewModels, conversor do Room e testes de tela.
- **Alternativas consideradas:** Agrupar os campos em classes menores ou trocar as propriedades por métodos (descartadas: exigem mudar telas ou testes existentes, o que não é permitido).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-011: Cliente

- **Regra violada:** 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/clientes/Cliente.kt`, classe `Cliente`
- **Motivo técnico:** O id é lido pelo repositório do Room, pelos ViewModels e pelos repositórios em memória dos testes existentes. Os demais campos já são privados.
- **Alternativas consideradas:** Deixar só ehODoId() (descartada: o repositório precisa do número para gravar e os testes existentes leem id).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-012: Cadastrado

- **Regra violada:** 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/clientes/ResultadoDoCadastro.kt`, classe `Cadastrado`
- **Motivo técnico:** Resultado selado que carrega o dado para quem chamou; a propriedade é lida em CadastroDeClienteViewModel, CadastroDeClientesTest e ComposicaoDoAppTest.
- **Alternativas consideradas:** Trocar a propriedade por um método ou por uma função de retorno (descartadas: quebram quem já lê a propriedade nas telas ou nos testes existentes).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-013: DadosInvalidos

- **Regra violada:** 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/clientes/ResultadoDoCadastro.kt`, classe `DadosInvalidos`
- **Motivo técnico:** Resultado selado que carrega o dado para quem chamou; a propriedade é lida em CadastroDeClienteViewModel, que mostra o motivo ao usuário.
- **Alternativas consideradas:** Trocar a propriedade por um método ou por uma função de retorno (descartadas: quebram quem já lê a propriedade nas telas ou nos testes existentes).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-014: HistoricoDoCliente

- **Regra violada:** 4, 8, 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/historico/HistoricoDoCliente.kt`, classe `HistoricoDoCliente`
- **Motivo técnico:** Objeto só de leitura, montado campo a campo e lido pelo nome em CadastroDeClienteViewModel e HistoricoDeReservasTest. A lista fica ao lado dos totais (regra 4) porque telas e testes existentes leem os dois do mesmo objeto.
- **Alternativas consideradas:** Agrupar os campos em classes menores ou trocar as propriedades por métodos (descartadas: exigem mudar telas ou testes existentes, o que não é permitido).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-015: ReservaDoHistorico

- **Regra violada:** 8, 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/historico/HistoricoDoCliente.kt`, classe `ReservaDoHistorico`
- **Motivo técnico:** Objeto só de leitura, montado campo a campo e lido pelo nome em CadastroDeClienteViewModel e HistoricoDeReservasTest.
- **Alternativas consideradas:** Agrupar os campos em classes menores ou trocar as propriedades por métodos (descartadas: exigem mudar telas ou testes existentes, o que não é permitido).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-016: HistoricoEncontrado

- **Regra violada:** 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/historico/ResultadoDoHistorico.kt`, classe `HistoricoEncontrado`
- **Motivo técnico:** Resultado selado que carrega o dado para quem chamou; a propriedade é lida em CadastroDeClienteViewModel e HistoricoDeReservasTest.
- **Alternativas consideradas:** Trocar a propriedade por um método ou por uma função de retorno (descartadas: quebram quem já lê a propriedade nas telas ou nos testes existentes).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-017: DadosDoLembrete

- **Regra violada:** 8, 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/lembretes/LembreteDeReserva.kt`, classe `DadosDoLembrete`
- **Motivo técnico:** Objeto só de leitura, montado campo a campo e lido pelo nome em AgendadorDeLembretesComAlarmManager, que repassa cada campo ao Android, e em testes existentes.
- **Alternativas consideradas:** Agrupar os campos em classes menores ou trocar as propriedades por métodos (descartadas: exigem mudar telas ou testes existentes, o que não é permitido).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-018: Configuracoes

- **Regra violada:** 8, 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/preferencias/ConfiguracoesDoApp.kt`, classe `Configuracoes`
- **Motivo técnico:** Retrato das três configurações, construído com três argumentos e comparado por testes existentes (LeitorDeBackupTest, GeradorDeBackupTest e ImportacaoDeBackupTest).
- **Alternativas consideradas:** Agrupar os campos em classes menores ou trocar as propriedades por métodos (descartadas: exigem mudar telas ou testes existentes, o que não é permitido).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-019: DadosDoRelatorioMensal

- **Regra violada:** 4, 8, 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/relatorio/DadosDoRelatorioMensal.kt`, classe `DadosDoRelatorioMensal`
- **Motivo técnico:** Objeto só de leitura, montado campo a campo e lido pelo nome em GeradorDeRelatorioPdf, ResumoFinanceiroViewModel e RelatorioMensalTest. A lista fica ao lado dos totais (regra 4) porque telas e testes existentes leem os dois do mesmo objeto.
- **Alternativas consideradas:** Agrupar os campos em classes menores ou trocar as propriedades por métodos (descartadas: exigem mudar telas ou testes existentes, o que não é permitido).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-020: ReservaDoRelatorio

- **Regra violada:** 8, 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/relatorio/DadosDoRelatorioMensal.kt`, classe `ReservaDoRelatorio`
- **Motivo técnico:** Objeto só de leitura, montado campo a campo e lido pelo nome em GeradorDeRelatorioPdf e RelatorioMensalTest.
- **Alternativas consideradas:** Agrupar os campos em classes menores ou trocar as propriedades por métodos (descartadas: exigem mudar telas ou testes existentes, o que não é permitido).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-021: RelatorioGerado

- **Regra violada:** 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/relatorio/ResultadoDoRelatorioMensal.kt`, classe `RelatorioGerado`
- **Motivo técnico:** Resultado selado que carrega o dado para quem chamou; a propriedade é lida em ResumoFinanceiroViewModel e RelatorioMensalTest.
- **Alternativas consideradas:** Trocar a propriedade por um método ou por uma função de retorno (descartadas: quebram quem já lê a propriedade nas telas ou nos testes existentes).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-022: IdDaReserva

- **Regra violada:** 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/reservas/Reserva.kt`, classe `IdDaReserva`
- **Motivo técnico:** O número é a chave usada nas consultas do Room, o id do alarme do Android e é comparado por testes existentes.
- **Alternativas consideradas:** Expor só um método emNumero() (descartada: os testes existentes e os ViewModels leem a propriedade valor).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-023: DadosDaReserva

- **Regra violada:** 8, 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/reservas/Reserva.kt`, classe `DadosDaReserva`
- **Motivo técnico:** Objeto só de leitura, montado campo a campo e lido pelo nome em telas, ViewModels, conversor do Room e testes de tela.
- **Alternativas consideradas:** Agrupar os campos em classes menores ou trocar as propriedades por métodos (descartadas: exigem mudar telas ou testes existentes, o que não é permitido).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-024: Reserva

- **Regra violada:** 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/reservas/Reserva.kt`, classe `Reserva`
- **Motivo técnico:** As propriedades id, idDoCliente e periodo são lidas pelo repositório do Room, pelos ViewModels e por testes existentes. São calculadas: a classe guarda só duas variáveis, ambas privadas.
- **Alternativas consideradas:** Trocar por métodos (descartada: quebra telas e testes existentes). Dentro do domínio, a leitura já foi trocada por perguntas como ehNova() e pertenceA().
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-025: ResumoDoMes

- **Regra violada:** 8, 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/resumo/ResumoDoMes.kt`, classe `ResumoDoMes`
- **Motivo técnico:** Objeto só de leitura, montado campo a campo e lido pelo nome em TelaDoResumoFinanceiro, ResumoFinanceiroViewModel e CalculadoraDoResumoMensalTest.
- **Alternativas consideradas:** Agrupar os campos em classes menores ou trocar as propriedades por métodos (descartadas: exigem mudar telas ou testes existentes, o que não é permitido).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-026: Salva

- **Regra violada:** 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/servicos/ResultadoDoAgendamento.kt`, classe `Salva`
- **Motivo técnico:** Resultado selado que carrega o dado para quem chamou; a propriedade é lida em ViewModels, AgendamentoDeReservasTest e ComposicaoDoAppTest.
- **Alternativas consideradas:** Trocar a propriedade por um método ou por uma função de retorno (descartadas: quebram quem já lê a propriedade nas telas ou nos testes existentes).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-027: Recusada

- **Regra violada:** 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/servicos/ResultadoDoAgendamento.kt`, classe `Recusada`
- **Motivo técnico:** Resultado selado que carrega o dado para quem chamou; a propriedade é lida em FormularioDeReservaViewModel, que traduz o motivo para o usuário.
- **Alternativas consideradas:** Trocar a propriedade por um método ou por uma função de retorno (descartadas: quebram quem já lê a propriedade nas telas ou nos testes existentes).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-028: Periodo

- **Regra violada:** 9
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/regras/valores/Periodo.kt`, classe `Periodo`
- **Motivo técnico:** A entrada e a saída são lidas pelas telas, pelos ViewModels, pelo conversor do Room e por testes existentes.
- **Alternativas consideradas:** Expor só métodos de formatação (descartada: o Room grava as datas em milissegundos e as telas editam cada campo).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-029: nomes do Compose

- **Regra violada:** 6
- **Arquivo e local:** `app/src/test/java/com/chacara/diarias/qualidade/VerificadorDeNomes.kt`, método `ehConvencaoDoCompose`; vale para as funções `@Composable` e para cores, ícones, fontes e formas em `telas/`
- **Motivo técnico:** O Compose adota inicial maiúscula para funções que emitem interface e para constantes de tema, e a ferramenta de lint do Android acusa o contrário. As nove regras não têm uma só para maiúsculas; a de nomes (6) é a mais próxima.
- **Alternativas consideradas:** Renomear as funções e os valores (descartada: contraria o framework e altera as telas). Comentar cada uma das linhas nas telas (descartada pelo usuário: edita arquivos do front-end).
- **Aprovação:** usuário, 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027

## EXC-030: variável resDir em teste existente

- **Regra violada:** 6
- **Arquivo e local:** `app/src/test/java/com/chacara/diarias/qualidade/VerificadorDeNomes.kt`, constante `NOMES_ACEITOS_EM_TESTES`; o nome está em `TemaDeAberturaUnitTest.kt`
- **Motivo técnico:** A variável é de um teste existente do front-end, que não pode ser alterado. O nome repete a pasta res/ do Android.
- **Alternativas consideradas:** Renomear a variável (descartada: altera um teste existente). Deixar os testes fora da verificação (descartada: esconderia erros novos).
- **Aprovação:** agente aprovador (Opus), 24/12/2026
- **Situação:** aprovada
- **Data de revisão:** 24/06/2027
