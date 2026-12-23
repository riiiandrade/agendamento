# Skills do projeto

Documentos de habilidades que os agentes usam.

## Skill: padroes-codigo
Aplicar SOLID e Object Calisthenics em todo código novo. Ver PADROES_CODIGO.md.

## Skill: testes-primeiro
Escrever o teste antes da classe e conferir que ele falha antes de implementar. Ver TESTES.md.

## Skill: regras-de-preco
Calcular valor de reserva dia a dia, com dias de semana e fim de semana (sábado e domingo). Valor manual prevalece.

## Skill: conflito-de-reserva
Verificar se um período se sobrepõe a outra reserva ou a um dia bloqueado, antes de salvar.

## Skill: calendario-compose
Montar o calendário mensal em Compose, com dias reservados e bloqueados em cores diferentes.

## Skill: commit-por-funcionalidade
Quando o agente aprovador, que orquestra os subagentes, confirmar que uma funcionalidade está pronta e passou por todos os testes, ele faz um commit com o nome da funcionalidade.
- Só commitar depois da aprovação. Nunca commitar código com testes falhando.
- Mensagem no formato: `feat: <nome da funcionalidade>`, por exemplo `feat: conflito de reserva`.
- Um commit por funcionalidade, não um commit por arquivo.
- Antes do commit, conferir que o `.gitignore` está na raiz e que nenhum arquivo ignorado entrou no commit.
