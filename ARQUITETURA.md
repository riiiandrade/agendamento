# Arquitetura do app de diárias

## Escolha
Arquitetura em camadas recomendada pelo Google para apps Android modernos: camada de interface (UI), camada de domínio (regras de negócio) e camada de dados. Com Jetpack Compose para as telas, ViewModel com StateFlow para o estado de cada tela, fluxo de dados unidirecional e coroutines com Flow entre as camadas.

Por que essa escolha para este app:
- O Google recomenda pelo menos duas camadas: UI e dados. A camada de domínio é opcional, mas faz sentido aqui porque as regras (preço, conflito, bloqueio, saldo) são o coração do app e precisam ser testadas sem Android.
- Estado em um único lugar por tela (ViewModel), que sobrevive a rotações de tela.
- Dados em uma única fonte de verdade: o Room. A tela sempre observa o banco, nunca uma cópia.
- Fluxo unidirecional: a tela envia ações ao ViewModel, que atualiza o estado, que a tela renderiza.
- Sem eventos do ViewModel para a tela: o resultado de cada ação vira uma mudança de estado.
- Uma única Activity, com navegação Compose entre as telas.

## Camadas e pacotes

```
app/src/main/java/com/chacara/diarias/
├── telas/            UI: telas Compose e componentes visuais
├── estado/           ViewModels e modelos de estado de cada tela
├── dominio/          Regras de negócio, sem Android
│   ├── preco/        cálculo de preço (dia de semana, fim de semana, valor manual)
│   ├── reservas/     conflito de reserva, status de pagamento, coleção Reservas
│   ├── bloqueio/     datas bloqueadas
│   └── resumo/       resumo financeiro mensal
├── dados/            Room: entidades, DAOs, banco e repositórios
│   ├── entidades/
│   ├── dao/
│   └── repositorios/
├── lembretes/        AlarmManager e NotificationManager
├── backup/           exportação dos dados para arquivo
└── acesso/           BiometricPrompt (bloqueio do celular)
```

## Regra de dependência
Dependências apontam sempre para dentro:
- `telas` conhece `estado`.
- `estado` conhece `dominio` e `dados` (por meio dos repositórios).
- `dominio` não conhece Android, Room nem Compose. Só Kotlin puro.
- `dados` implementa as interfaces de repositório definidas em `dominio`.

Assim, o `dominio` pode ser testado com testes unitários comuns, sem emulador.

## Fluxo de uma reserva
1. Usuário preenche o formulário em `telas`.
2. A tela envia a ação ao `ViewModel` de reservas em `estado`.
3. O ViewModel chama `CalculadoraDePreco` e `VerificadorDeConflito` em `dominio`.
4. Se aprovado, o ViewModel pede ao repositório para salvar.
5. O repositório grava no Room em `dados`.
6. O Room emite a lista nova por Flow, o ViewModel atualiza o estado e a tela redesenha.

## Injeção de dependência
Manual, por um objeto de composição simples (sem framework), porque o app é pequeno. Se crescer, trocar por Hilt.

## Padrões que valem em todas as camadas
Os padrões de PADROES_CODIGO.md continuam obrigatórios: SOLID, Object Calisthenics e nomes descritivos. O ViewModel também segue responsabilidade única: um ViewModel por tela, sem regra de negócio dentro dele.

## Testes por camada
- `dominio`: testes unitários (JUnit), sem Android.
- `dados`: testes de DAO com Room em memória.
- `estado`: testes de ViewModel com dispatcher de teste.
- `telas`: testes de interface Compose.
