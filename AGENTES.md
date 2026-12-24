# Agentes

## Agente construtor
- **Modelo:** Sonnet 5.6, via Claude Code.
- **Função:** escreve o código, seguindo PADROES_CODIGO.md.
- **Regra:** antes de escrever uma classe, deve existir o teste dela, escrito pelo verificador.

## Agente verificador
- **Função:** escreve e executa os testes, seguindo TESTES.md.
- **Regra:** reporta falhas ao construtor e confere se o código segue os padrões.

## Agente aprovador
- **Modelo:** Opus 5.6.
- **Função:** revisa o que foi construído e aprova o que vai para o código final.
- **Regra:** nada entra no código final sem aprovação dele.
- **Papel de orquestração:** coordena construtor e verificador no back-end.

## Front-end
As telas são orquestradas pelo Gemini Neon e construídas pelo Gemini Helium, seguindo FRONTEND_GEMINI.md.

## Commit por funcionalidade
- Quem faz o commit é o agente aprovador, que orquestra os subagentes.
- Só após ele confirmar que a funcionalidade está funcionando e que passou por todos os testes.
- O commit leva o nome da funcionalidade, no formato `feat: <nome da funcionalidade>`.
- Detalhes na skill `commit-por-funcionalidade`, em SKILLS.md.

## Exceções de calistenia
- Uma exceção só existe quando a regra não pode ser cumprida sem quebrar o Room, o Compose, o Android ou um teste existente.
- Exceção fora do domínio pode ser aprovada pelo agente aprovador (Opus), com registro em EXCECOES_CALISTENIA.md.
- Exceção no domínio (dominio/, que neste projeto é a pasta `regras/`) precisa da confirmação do usuário. Sem ela, fica "pendente" e o código não muda.
- Ninguém cria exceção para evitar uma correção fácil.
- Cada trecho que quebra uma regra aprovada leva o comentário `// EXC-nnn`. O modelo está em MODELO_EXCECAO.md.
