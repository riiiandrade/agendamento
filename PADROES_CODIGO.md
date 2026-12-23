# Padrões de código

Todo código deste projeto segue SOLID e Object Calisthenics. Os dois se reforçam: SOLID define a responsabilidade de cada classe, e Object Calisthenics define o formato do código.

## SOLID

- **S: Responsabilidade única.** Cada classe tem um único motivo para mudar. Cada método faz uma única coisa.
  - Exemplo: `CalculadoraDePreco` calcula preços. Não grava no banco nem monta telas.
- **O: Aberto para extensão, fechado para alteração.** Novas regras de preço entram como novas classes, sem mexer nas existentes.
- **L: Substituição de Liskov.** Uma implementação de uma interface pode substituir outra sem quebrar o comportamento esperado.
- **I: Segregação de interfaces.** Interfaces pequenas e específicas. Ninguém implementa métodos que não usa.
- **D: Inversão de dependência.** Regras de negócio dependem de interfaces, não de Room ou de telas diretamente.

## Object Calisthenics (nove regras de Jeff Bay, 2008)

São exercícios de disciplina, publicados no livro *The ThoughtWorks Anthology*. Valem para código novo e para as regras de negócio. Nas telas Compose, podem ser relaxadas quando o framework exigir.

1. **Um nível de indentação por método.** Evite `if` dentro de `for` dentro de `if`. Extraia blocos para métodos menores.
   - Ruim: um método com três níveis de `if` e `for`.
   - Bom: `verificarConflitos()` chama `periodoSobreposto()`, que faz só a comparação.
2. **Não use a palavra-chave `else`.** Use retornos antecipados (guard clauses) ou polimorfismo.
   - Exemplo: `if (valorRecebido == null) return SEM_INFORMACAO` no início do método.
3. **Encapsule tipos primitivos e strings quando tiverem comportamento.**
   - Exemplo: `Valor` para dinheiro, com soma e comparação, em vez de `Double`. `Cpf` valida o próprio formato.
4. **Use coleções de primeira classe.** Uma lista de reservas fica dentro de uma classe própria, como `Reservas`, com métodos como `temConflitoCom(periodo)`.
5. **Apenas um ponto por linha.** Evite encadeamentos como `a.b().c().d()`.
6. **Não abrevie nomes.** `reserva` em vez de `res`, `clienteCadastrado` em vez de `cli`.
7. **Mantenha entidades pequenas.** Classes e métodos curtos, com uma responsabilidade clara.
8. **Limite as variáveis de instância por classe.** Poucas dependências por classe; se crescer, divida a classe.
9. **Não exponha dados por getters, setters ou propriedades públicas quando possível.** Prefira que o objeto faça o trabalho, por exemplo `reserva.marcarComoPaga()`, em vez de `reserva.status = PAGO`.
   - Observação: as fontes divergem na redação das regras 8 e 9. Esta é a versão adotada no projeto.

## Nomes
- Classes, métodos, atributos, variáveis e pacotes com nomes que dizem o que fazem.
- Sem abreviações. Ex.: `calcularValorDaReserva()` em vez de `calcVal()`.
- Pacotes por camada: `telas`, `regras`, `dados`, `lembretes`, `acesso`.

## Separação de camadas
- **telas:** Compose, sem regra de negócio.
- **regras:** cálculo de preço, conflito de reserva, bloqueio de datas, saldo e resumo financeiro. Testáveis sem interface.
- **dados:** Room, DAOs e entidades.
- **lembretes:** agendamento e exibição de notificações.
- **acesso:** bloqueio do celular via BiometricPrompt.
