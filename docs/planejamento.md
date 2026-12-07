# Entrega Final

## O que muda entre os quatro jogos

| Item | Liga dos Pontos | Jogo da Velha | Connect Four | Damas Internacionais |
|---|---|---|---|---|
| Tabuleiro | 3x3, com paredes | 3x3 | 6x7 | 10x10, só casas escuras |
| Jogada | linha, coluna e lado da parede | linha e coluna | só a coluna | casa de origem e casa de destino |
| Efeito da jogada | coloca uma parede | coloca uma peça na célula | a peça cai até a última linha livre da coluna | move a peça na diagonal; pode capturar pulando uma peça adversária |
| Peças no início | nenhuma | nenhuma | nenhuma | 20 por jogador, definidas no JSON |
| Turno | repete se fechar caixinha | sempre alterna | sempre alterna | sempre alterna |
| Vitória | mais pontos com o tabuleiro cheio | alinhar N peças (3 por padrão) | alinhar 4 peças | eliminar todas as peças do adversário |
| Empate | pontos iguais | tabuleiro cheio sem alinhamento | tabuleiro cheio sem alinhamento | não há: a partida só termina com vitória |
| Fim de jogo | tabuleiro cheio | alguém vence ou tabuleiro cheio | alguém vence ou tabuleiro cheio | alguém vence |
| Pontuação | usada | não usada | não usada | não decide a vitória |
| Promoção | não tem | não tem | não tem | peça comum que chega ao fim do tabuleiro vira dama |
| Peça do jogador | marca a caixinha | X ou O | X ou O | x ou o (dama: X ou O) |


## Lista de abstrações da engine

| Interface | Pergunta que responde | Liga dos Pontos | Jogo da Velha | Connect Four | Damas |
|---|---|---|---|---|---|
| `MoveRule` | a jogada é válida? o que ela faz no tabuleiro? | parede em um lado da célula (`WALL_ON_CELL_SIDE`) | peça numa célula vazia (`EMPTY_POSITION`) | peça cai na coluna (`GRAVITY`) | movimento diagonal (`DIAGONAL`) |
| `CaptureRule` | a jogada captura alguma peça? | não usa | não usa | não usa | pula e tira a peça adversária (`DRAUGHTS`) |
| `PromotionRule` | a peça muda de tipo? | não usa | não usa | não usa | vira dama na última linha (`REACH_OPPOSITE_END`) |
| `TurnRule` | quem joga depois? | repete se pontuou (`EXTRA_TURN_ON_SCORE`) | sempre alterna (`ALTERNATE`) | sempre alterna (`ALTERNATE`) | sempre alterna (`ALTERNATE`) |
| `WinCondition` | quem venceu? | mais pontos (`MOST_POINTS`) | alinhar 3 (`ALIGNMENT`) | alinhar 4 (`ALIGNMENT`) | eliminação (`ELIMINATION`) |
| `EndCondition` | a partida acabou? | tabuleiro cheio (`BOARD_FULL`) | alguém venceu **ou** tabuleiro cheio (`WIN_OR_BOARD_FULL`) | alguém venceu **ou** tabuleiro cheio (`WIN_OR_BOARD_FULL`) | alguém venceu (`WIN`) |

### Duas observações:

- Para o `TurnRule` funcionar, a jogada devolve a informação "pontuou ou não": o `MoveRule.apply` retorna `true` quando o jogador pontua, e a `TurnRule` usa isso para decidir quem joga depois.
- As `EndCondition` que dependem de vitória (`WIN_OR_BOARD_FULL` e `WIN`) recebem uma `WinCondition` no construtor, o que é composição, um dos conceitos que o PDF pede.

## O que é configurável em cada jogo

**Dois tipos de coisa:**

- Parâmetros: linhas, colunas, quantidade de jogadores, símbolos, quantidade de peças para alinhar.
- Escolha de regra: qual MoveRule, qual TurnRule, qual WinCondition, qual EndCondition.

## Formato json


```json
{
  "game": "Jogo da Velha",
  "board": { "rows": 3, "columns": 3 },
  "players": { "count": 2, "symbols": ["X", "O"] },
  "rules": {
    "placement": "EMPTY_POSITION",
    "turn": "ALTERNATE",
    "winCondition": { "type": "ALIGNMENT", "quantity": 3 },
    "endCondition": "WIN_OR_BOARD_FULL"
  }
}
```
```json
{
  "game": "Liga dos Pontos",
  "board": { "rows": 3, "columns": 3 },
  "players": { "count": 2, "symbols": ["A", "B"] },
  "rules": {
    "placement": "WALL_ON_CELL_SIDE",
    "turn": "EXTRA_TURN_ON_SCORE",
    "winCondition": { "type": "MOST_POINTS" },
    "endCondition": "BOARD_FULL"
  }
}
```

## Diagrama de classes

![Rascunho do diagrama](diagrama.png)