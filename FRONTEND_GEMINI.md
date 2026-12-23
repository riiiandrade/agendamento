# Front-end (Gemini)

## Papéis
- **Gemini Neon:** orquestra o front-end. Define a estrutura das telas, decide a ordem de construção e aprova o resultado.
- **Gemini Helium:** constrói o código das telas em Jetpack Compose, como subagente em paralelo.

## Regras
- Mesmos padrões de PADROES_CODIGO.md: SOLID, Object Calisthenics e nomes descritivos.
- Mesmas regras de testes de TESTES.md: teste automatizado para cada tela e interação.
- Telas não contêm regra de negócio. Cálculo de preço, conflito e saldo vêm das classes de regras.
- Quem liga as telas às regras é o Gemini Neon, definindo as interfaces que as telas recebem.

## Telas
Descritas em TELAS.md.
