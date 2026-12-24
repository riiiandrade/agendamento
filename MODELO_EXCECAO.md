# Modelo de exceção

Copie o bloco abaixo para o fim de EXCECOES_CALISTENIA.md, troque `EXC-000` pelo próximo número livre e preencha todos os campos. Depois, coloque o comentário `// EXC-nnn` na linha do código que quebra a regra.

```markdown
## EXC-000: nome curto

- **Regra violada:** (número de 1 a 9; se a classe quebrar mais de uma, separe por vírgula)
- **Arquivo e local:** `app/src/main/java/com/chacara/diarias/...`, classe ou método `Nome`
- **Motivo técnico:** (o que quebraria no Room, no Compose, no Android ou em um teste existente)
- **Alternativas consideradas:** (cada alternativa e por que foi descartada)
- **Aprovação:** (usuário ou agente aprovador (Opus)), dd/mm/aaaa
- **Situação:** pendente
- **Data de revisão:** dd/mm/aaaa
```

A situação é `pendente` ou `aprovada`. No domínio (`regras/`), só passa a `aprovada` com a confirmação do usuário.
