# Board Game Engine

Game Engine genérica para jogos de tabuleiro, desenvolvida em Java como projeto da disciplina de **Linguagem de Programação Orientada a Objetos (LPOO)**.

O projeto tem como objetivo construir uma Engine capaz de interpretar arquivos de configuração JSON e, a partir deles, instanciar e executar diferentes jogos de tabuleiro, reutilizando os mesmos componentes e comportamentos sempre que possível.

## Equipe

- Djullyene da Silva Cordeiro
- Giulia Sousa Mendes

## Status do projeto

🚧 Em desenvolvimento — Checkpoint 2

| Etapa | Data | Status |
|---|---|---|
| Checkpoint 1 — Primeiro jogo | 14/10 | ✅ Concluído |
| Checkpoint 2 — Generalização da Engine | 25/11 | ✅ Concluído |
| Entrega final | 07/12 | 🚧 Em andamento |

- **Checkpoint 1 — Primeiro jogo:** implementação de um jogo de tabuleiro funcional em Java, executado pelo terminal, com suas principais mecânicas e regras.
- **Checkpoint 2 — Generalização da Engine:** adaptação da implementação para executar pelo menos dois jogos diferentes a partir de arquivos JSON, compartilhando componentes.
- **Entrega final — Engine extensível:** conclusão da Engine, com configurações validadas e suporte a novos jogos que utilizem comportamentos já implementados, sem alterações no código-fonte.

## Índice

- [Visão geral](#visão-geral)
- [Como executar](#como-executar)
- [Como a Engine funciona](#como-a-engine-funciona)
- [Principais componentes](#principais-componentes)
- [Configurando um novo jogo](#configurando-um-novo-jogo)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Histórico de desenvolvimento](#histórico-de-desenvolvimento)
- [Roadmap](#roadmap)
- [Diagrama de classes](#diagrama-de-classes)
- [Referências](#referências)

---

## Visão geral

O objetivo da Board Game Engine é permitir que diferentes jogos de tabuleiro sejam executados sem que seja necessário implementar um conjunto de classes específico para cada jogo.

A definição de cada partida estará em um arquivo de configuração `.json`, que descreve características como:

- Tipo e dimensões do tabuleiro;
- Quantidade de jogadores e seus símbolos;
- Tipos de peças e suas posições iniciais;
- Tipos de movimentos permitidos;
- Regras de movimentação e posicionamento;
- Regras de captura, quando aplicáveis;
- Funcionamento dos turnos;
- Condições de vitória;
- Condições de empate e encerramento.

A Engine interpreta essas informações e instancia os componentes necessários para executar a partida.

**Requisito fundamental:** um novo jogo que utilize comportamentos já suportados pela Engine deverá poder ser adicionado apenas por meio de um novo arquivo de configuração, sem necessidade de alterar o código-fonte.

### Comparação entre os jogos

## O que muda entre os quatro jogos

| Item | Liga dos Pontos | Jogo da Velha | Connect Four | Damas Internacionais |
|---|---|---|---|---|
| Tabuleiro | 3x3, com paredes | 3x3 | 6x7 | 10x10 |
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

---

## Como executar

A Engine será executada pelo terminal.

Ao iniciar o programa, será exibido um menu com os jogos encontrados na pasta `games/`. O usuário poderá selecionar qual partida deseja jogar ou encerrar o programa.

O menu deverá identificar automaticamente os arquivos `.json` disponíveis, sem exigir que os nomes dos jogos sejam cadastrados manualmente no código.

Após selecionar um jogo, a Engine carregará e validará sua configuração, criará os componentes necessários e iniciará a partida.

Ao terminar, o usuário poderá voltar ao menu para selecionar outro jogo.

A Engine é executada pelo terminal. Ao iniciar, é exibido um menu com os jogos encontrados na pasta `games/`. O usuário escolhe uma partida ou encerra o programa. O menu identifica automaticamente os arquivos `.json`, sem cadastro manual no código.

Após a escolha, a Engine carrega e valida a configuração, cria os componentes e inicia a partida. Ao terminar, o usuário volta ao menu.

### Compilação e execução

Na raiz do projeto, com o `gson-2.11.0.jar` na pasta `lib/`:

**Windows (PowerShell):**

```powershell
javac -d bin -cp lib\gson-2.11.0.jar (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
java -cp "bin;lib\gson-2.11.0.jar" Main
```

**Linux / macOS:**

```bash
javac -d bin -cp lib/gson-2.11.0.jar $(find src -name "*.java")
java -cp "bin:lib/gson-2.11.0.jar" Main
```

Execute sempre a partir da raiz do projeto, porque a Engine procura os jogos na pasta `games/`.

---

## Como a Engine funciona

A arquitetura separa a configuração do jogo, a criação dos objetos e a execução da partida.

O fluxo geral é:

```text
       INÍCIO DO PROGRAMA
               |
               v
       Procurar arquivos JSON
           em games/
               |
               v
        Exibir menu de jogos
               |
               v
        Selecionar configuração
               |
               v
           GameLoader
               |
               v
           GameConfig
               |
               v
       Validar configuração
               |
               v
           GameFactory
               |
               v
      Criar componentes do jogo
               |
               v
          GameManager
               |
               v
       Executar partida
               |
               v
       Encerrar ou voltar
          ao menu
```

### 1. Seleção do jogo

O programa procura os arquivos `.json` existentes na pasta `games/` e apresenta as opções encontradas.

Dessa forma, novos jogos podem ser disponibilizados sem alterações no menu.

### 2. Leitura da configuração

O `GameLoader` é responsável por carregar o arquivo JSON e convertê-lo em um objeto `GameConfig`.

Essa etapa permite que a Engine trabalhe com os dados do jogo por meio de objetos Java, em vez de manipular diretamente o conteúdo textual do arquivo.

### 3. Validação

A configuração deve ser verificada antes da criação da partida.

Entre as verificações previstas estão:

- Presença dos campos obrigatórios;
- Valores válidos para as dimensões do tabuleiro;
- Quantidade e identificação dos jogadores;
- Existência dos tipos de tabuleiro, peças e movimentos solicitados;
- Reconhecimento das regras configuradas;
- Compatibilidade entre os componentes escolhidos;
- Validade das posições iniciais.

Caso a configuração seja inválida, a Engine deverá apresentar uma mensagem que identifique o problema.

A validação é feita pelo `ConfigValidator` (campos obrigatórios, dimensões, jogadores e símbolos, quantidade de alinhamento e compatibilidade entre regra de jogada e tabuleiro) e pelas fábricas (`GameFactory` e `RuleFactory`), que recusam tipos de tabuleiro, peças e regras desconhecidos. Qualquer erro aparece como mensagem amigável, sem stack trace, e o programa volta ao menu.

### 4. Instanciação dos componentes

A `GameFactory` é responsável por criar os objetos necessários para a partida com base nas informações validadas.

Isso inclui o tabuleiro, os jogadores, as peças, os movimentos e as regras correspondentes.

A escolha dos componentes deverá respeitar a compatibilidade entre eles. Por exemplo, um jogo baseado na colocação de paredes deverá utilizar um tabuleiro e um tipo de movimento que suportem essa mecânica.

### 5. Execução da partida

O `GameManager` é responsável por coordenar a partida.

De maneira geral, o fluxo de uma jogada será:

1. Identificar o jogador da vez;
2. Receber uma ação pela interface;
3. Verificar se o movimento é válido;
4. Aplicar o movimento ao tabuleiro;
5. Processar os efeitos da jogada: captura (se houver) e promoção (se houver)
6. Verificar as condições de vitória e encerramento;
7. Determinar o próximo jogador.

As regras configuradas determinam como cada etapa se comporta em cada jogo.

### 6. Encerramento

A partida termina quando a condição de encerramento configurada é satisfeita.

A Engine deverá identificar o resultado, apresentar as informações correspondentes e permitir que o usuário volte ao menu.

---

## Principais componentes

A Engine utiliza abstrações e polimorfismo para permitir que diferentes jogos compartilhem uma estrutura comum sem perder suas particularidades.

### Tabuleiro — Board

Representa a estrutura do tabuleiro e define as operações comuns aos seus tipos.

Exemplos:

- `GridBoard`: tabuleiro organizado em células;
- `WallsBoard`: tabuleiro que permite a colocação de paredes entre pontos.

Cada tipo de tabuleiro deverá trabalhar com os movimentos compatíveis com sua estrutura.

### Posição — Position

Representa a localização de uma célula no tabuleiro.

Possui coordenadas de linha (`row`) e coluna (`column`) e será uma classe imutável.

A posição não representa uma ação: ela identifica apenas um lugar no tabuleiro.

A posição não valida se existe no tabuleiro: essa verificação é feita pelo próprio tabuleiro (`cellExists`).

### Peça — Piece

Representa uma peça no tabuleiro. É uma classe imutável com:

- Jogador proprietário;
- Tipo, em texto (`DEFAULT`, `MAN`, `KING`).

O símbolo exibido vem do jogador proprietário, a menos que o JSON defina um símbolo próprio para o tipo. É o caso das Damas, onde a dama tem símbolo diferente da peça comum.

O tipo é um texto, e não um `enum`, porque vem do arquivo JSON: assim, um tipo novo não exige alterar o código. A GameFactory valida o texto e lança `InvalidConfigurationException` para tipos inexistentes.

Os jogos simples usam o tipo `DEFAULT`. Nas Damas, a promoção substitui a peça `MAN` da casa por uma nova peça `KING` do mesmo dono. No Liga dos Pontos, a caixinha fechada guarda uma peça `DEFAULT` do jogador que a fechou.

O tabuleiro é responsável por armazenar as peças e suas posições.

### Movimento — Movement

Representa a jogada que o jogador quer fazer.

`Movement` é uma classe abstrata, quase vazia, que serve de tipo comum: assim a Engine entrega a jogada à regra sem saber qual jogo está rodando. Cada subclasse tem só os campos que seu jogo usa:

- `CellMovement`: posição escolhida (Jogo da Velha);
- `ColumnMovement`: apenas a coluna, porque a linha é calculada pela regra de gravidade (Connect Four);
- `WallMovement`: célula e lado da parede (Liga dos Pontos);
- `PieceMovement`: posição de origem e de destino (Damas).

A regra de movimentação converte o `Movement` recebido para a subclasse que ela utiliza.

O movimento não é responsável por validar as regras do jogo. Essa responsabilidade pertence às regras de movimentação.

### Regras

As regras definem os comportamentos específicos de cada jogo.

A arquitetura prevê interfaces para separar responsabilidades:

| Componente | Responsabilidade |
|---|---|
| `MoveRule` | Montar a jogada a partir das respostas do jogador, validar e aplicar movimentos |
| `CaptureRule` | Validar e executar capturas |
| `PromotionRule` | Trocar uma peça por outra quando ela cumpre uma condição |
| `TurnRule` | Determinar o próximo jogador |
| `WinCondition` | Identificar o vencedor |
| `EndCondition` | Determinar se a partida terminou |

#### Regras usadas em cada jogo

## Lista de abstrações da engine

| Interface | Pergunta que responde | Liga dos Pontos | Jogo da Velha | Connect Four | Damas |
|---|---|---|---|---|---|
| MoveRule | a jogada é válida? o que ela faz no tabuleiro? | parede em um lado da célula (WALL_ON_CELL_SIDE) | peça numa célula vazia (EMPTY_POSITION) | peça cai na coluna (GRAVITY) | movimento diagonal (DIAGONAL) |
| CaptureRule | a jogada captura alguma peça? | não usa | não usa | não usa | pula e tira a peça adversária (DRAUGHTS) |
| PromotionRule | a peça muda de tipo? | não usa | não usa | não usa | vira dama na última linha (REACH_OPPOSITE_END) |
| TurnRule | quem joga depois? | repete se pontuou (EXTRA_TURN_ON_SCORE) | sempre alterna (ALTERNATE) | sempre alterna (ALTERNATE) | sempre alterna (ALTERNATE) |
| WinCondition | quem venceu? | mais pontos (MOST_POINTS) | alinhar 3 (ALIGNMENT) | alinhar 4 (ALIGNMENT) | eliminação (ELIMINATION) |
| EndCondition | a partida acabou? | tabuleiro cheio (BOARD_FULL) | alguém venceu ou tabuleiro cheio (WIN_OR_BOARD_FULL) | alguém venceu ou tabuleiro cheio (WIN_OR_BOARD_FULL) | alguém venceu (WIN) |

### Duas observações:

Para o TurnRule funcionar, a jogada devolve a informação "pontuou ou não": o MoveRule.apply retorna true quando o jogador pontua, e a TurnRule usa isso para decidir quem joga depois.
As EndCondition que dependem de vitória (WIN_OR_BOARD_FULL e WIN) recebem uma WinCondition no construtor, o que é composição, um dos conceitos que o PDF pede.

A `MoveRule` também informa à interface quais perguntas fazer (`requiredInputs`) e monta o `Movement` com as respostas (`buildMovement`). Assim a interface é genérica e não conhece nenhum jogo.

As implementações dessas regras poderão ser reutilizadas por diferentes jogos.

### Jogador — Player

Guarda o símbolo, o identificador (posição no array de jogadores, começando em 0), os pontos e, opcionalmente, uma direção (`Direction`: `UP`, `DOWN`, `LEFT`, `RIGHT`) que define o que é "para frente" para ele. Também guarda o símbolo próprio de certos tipos de peça (por exemplo, o da dama).

### Estado da partida — GameState

Anota de quem é a vez, se a partida terminou e quem venceu (vencedor `null` significa empate). Encerrar a partida e anotar o resultado acontecem juntos (`finish`).

### Configuração — GameConfig

Representa os dados carregados do JSON.

Sua estrutura deverá permitir descrever os componentes e comportamentos necessários para montar diferentes jogos sem depender de classes específicas de cada partida.

### Criação do jogo — GameFactory

Responsável por transformar a configuração validada em objetos concretos da Engine.

A fábrica deverá selecionar os tipos de tabuleiro, movimentos e regras compatíveis com o jogo.

---

## Configurando um novo jogo

Os jogos são descritos por arquivos JSON armazenados no diretório `games/`.

Para adicionar um jogo, a configuração deverá utilizar os tipos de tabuleiro, movimentos e regras já suportados pela Engine.

Cada jogo é configurado por dois tipos de coisa:

- **Parâmetros:** linhas, colunas, quantidade de jogadores, símbolos, quantidade de peças para alinhar.
- **Escolha de regra:** qual `MoveRule`, `TurnRule`, `WinCondition` e `EndCondition` usar.

### 1. Criar o arquivo JSON

Crie um arquivo com o nome do jogo no diretório `games/`.

Exemplo: `jogo_da_velha.json`.

O arquivo será identificado automaticamente pelo menu quando o programa for iniciado.

### 2. Definir as características do jogo

A configuração atual do Jogo da Velha utiliza o seguinte formato:

```json
{
    "game": "Jogo da Velha",

    "board": { 
        "type": "GRID", 
        "rows": 3, 
        "columns": 3 
    },

    "players": { 
        "count": 2, 
        "symbols":["X", "O"] 
    },

    "rules": {
        "move": "EMPTY_POSITION",
        "turn": "ALTERNATE",
        "winCondition": { 
            "type": "ALIGNMENT", 
            "quantity": 3 },
        "endCondition": "WIN_OR_BOARD_FULL"
    }
}
```

### 3. Entendendo os campos

As tabelas abaixo listam todos os campos aceitos e os valores que a Engine reconhece hoje. Um nome que não está na tabela faz o jogo parar com uma mensagem de erro (por exemplo, `Regra de vitória 'SUPER_WIN' não reconhecida.`).

#### Identificação e tabuleiro

| Campo | Obrigatório | Descrição | Valores aceitos |
|---|---|---|---|
| `game` | sim | Nome do jogo, mostrado ao iniciar a partida. | Texto livre. |
| `board.type` | sim | Tipo de tabuleiro. | `GRID` (só casas), `WALLS` (casas e paredes). |
| `board.rows` | sim | Quantidade de linhas. | Inteiro maior que 0. |
| `board.columns` | sim | Quantidade de colunas. | Inteiro maior que 0. |

#### Jogadores e peças

| Campo | Obrigatório | Descrição | Valores aceitos |
|---|---|---|---|
| `players.count` | sim | Quantidade de jogadores. | Inteiro, pelo menos 1, igual à quantidade de símbolos. |
| `players.symbols` | sim | Símbolo de cada jogador, na ordem de jogada. | Lista de textos, sem repetidos. |
| `players.directions` | não | Para que lado as peças de cada jogador andam. Só para jogos com peças que se movem. | Lista com `UP`, `DOWN`, `LEFT` ou `RIGHT`, um por jogador. |
| `pieces` | não | Peças do jogo. Se omitido, cada jogador usa peças `DEFAULT`. | Lista de peças. |
| `pieces.type` | sim (se houver `pieces`) | Tipo da peça. | `DEFAULT`, `MAN` (peça comum), `KING` (dama). |
| `pieces.symbol` | não | Símbolo próprio do tipo. Se omitido, usa o do jogador. | Texto. |
| `pieces.player` | sim (se houver `pieces`) | Dono da peça, contado a partir de 1. | Inteiro. |
| `pieces.initialPositions` | sim (se houver `pieces`) | Onde as peças começam, como `[linha, coluna]` a partir de 0. | Lista de posições (pode ser vazia). |

#### Regras

| Campo | Obrigatório | Descrição | Valores aceitos |
|---|---|---|---|
| `rules.move` | sim | Regra de jogada: o que o jogador informa e o que a jogada faz. | `EMPTY_POSITION`, `WALL_ON_CELL_SIDE`, `GRAVITY`, `DIAGONAL`. |
| `rules.capture` | não | Regra de captura. | `DRAUGHTS`. |
| `rules.promotion` | não | Regra de promoção de peças. | `REACH_OPPOSITE_END`. |
| `rules.turn` | sim | Quem joga depois. | `ALTERNATE`, `EXTRA_TURN_ON_SCORE`. |
| `rules.winCondition.type` | sim | Critério para decidir o vencedor. | `ALIGNMENT`, `MOST_POINTS`, `ELIMINATION`. |
| `rules.winCondition.quantity` | só com `ALIGNMENT` | Quantas peças em linha para vencer. | Inteiro maior que 0 que caiba no tabuleiro. |
| `rules.endCondition` | sim | Quando a partida termina. | `WIN_OR_BOARD_FULL`, `BOARD_FULL`, `WIN`. |

Significado dos valores:

- `EMPTY_POSITION`: coloca uma peça numa célula vazia.
- `WALL_ON_CELL_SIDE`: coloca uma parede num lado de uma célula. Exige `board.type` `WALLS`.
- `GRAVITY`: o jogador escolhe a coluna e a peça cai até a última linha livre.
- `DIAGONAL`: a peça comum anda uma casa na diagonal para a frente; a dama anda várias casas com o caminho livre.
- `DRAUGHTS`: captura das Damas, pulando uma peça adversária.
- `REACH_OPPOSITE_END`: a peça comum que chega à última linha do adversário vira dama.
- `ALTERNATE`: a vez passa para o próximo jogador.
- `EXTRA_TURN_ON_SCORE`: quem pontua joga de novo.
- `ALIGNMENT`: vence quem alinhar `quantity` peças na horizontal, vertical ou diagonal.
- `MOST_POINTS`: vence quem tiver mais pontos.
- `ELIMINATION`: vence o único jogador que ainda tem peças.
- `WIN_OR_BOARD_FULL`: termina quando alguém vence ou o tabuleiro enche.
- `BOARD_FULL`: termina quando o tabuleiro enche.
- `WIN`: termina quando alguém vence.

#### O que a Engine confere antes de começar

Ao carregar o arquivo, o `ConfigValidator` recusa a configuração, com uma mensagem clara, quando:

- falta um campo obrigatório;
- `rows` ou `columns` é menor ou igual a 0;
- `players.count` é menor que 1 ou diferente da quantidade de símbolos;
- há símbolos repetidos;
- `ALIGNMENT` está sem `quantity`, ou a `quantity` não cabe no tabuleiro;
- `WALL_ON_CELL_SIDE` é usado num tabuleiro que não é `WALLS`.

Arquivos com esses erros, para teste, ficam em `testes/invalidos/`.

#### Exemplos

Cada jogo suportado tem seu arquivo completo em `games/`:

| Jogo | Arquivo | Destaques |
|---|---|---|
| Jogo da Velha | `games/jogo_da_velha.json` | `GRID` 3x3, `EMPTY_POSITION`, alinhar 3 |
| Liga dos Pontos | `games/liga_pontos.json` | `WALLS`, `WALL_ON_CELL_SIDE`, `EXTRA_TURN_ON_SCORE`, `MOST_POINTS` |
| Connect Four | `games/connect_four.json` | `GRID` 6x7, `GRAVITY`, alinhar 4 |
| Damas Internacionais | `games/damas_internacionais.json` | `GRID` 10x10, `pieces`, `directions`, `DIAGONAL`, `DRAUGHTS`, `REACH_OPPOSITE_END`, `ELIMINATION` |

### 4. Configurar as mecânicas

A configuração deve representar as mecânicas do jogo.

Por exemplo, no Jogo da Velha:

- O tabuleiro é uma grade;
- A jogada consiste em posicionar uma peça em uma célula vazia;
- Os jogadores alternam seus turnos;
- A vitória ocorre quando um jogador alinha três peças;
- A partida termina quando alguém vence ou quando o tabuleiro fica cheio.

No Liga dos Pontos:

- O tabuleiro permite a colocação de paredes;
- A jogada identifica uma célula e um dos seus lados;
- O jogador recebe outra jogada quando fecha uma caixinha;
- A vitória é determinada pela maior pontuação;
- A partida termina quando o tabuleiro está cheio.

### 5. Verificar a compatibilidade

Não basta que os nomes das regras estejam presentes no JSON.

Os componentes escolhidos precisam ser compatíveis entre si.

Por exemplo, uma configuração que utiliza `WallMovement` deverá instanciar um tabuleiro capaz de armazenar e processar paredes.

### 6. Executar o jogo

Salve o arquivo JSON na pasta `games/` e execute a Engine.

O jogo deverá aparecer automaticamente no menu, desde que sua configuração seja válida e utilize recursos suportados.


### 7. Exemplo com peças e direções (Damas)

```json
{
    "game": "Damas Internacionais",
    "board": { "type": "GRID", "rows": 10, "columns": 10 },
    "players": {
        "count": 2,
        "symbols": ["x", "o"],
        "directions": ["DOWN", "UP"]
    },
    "pieces": [
        { "type": "MAN", "player": 1, "initialPositions": [[0, 1], [0, 3]] },
        { "type": "MAN", "player": 2, "initialPositions": [[9, 0], [9, 2]] },
        { "type": "KING", "symbol": "X", "player": 1, "initialPositions": [] },
        { "type": "KING", "symbol": "O", "player": 2, "initialPositions": [] }
    ],
    "rules": {
        "move": "DIAGONAL",
        "capture": "DRAUGHTS",
        "promotion": "REACH_OPPOSITE_END",
        "turn": "ALTERNATE",
        "winCondition": { "type": "ELIMINATION" },
        "endCondition": "WIN"
    }
}
```

O exemplo acima é abreviado (o jogo real tem 20 peças por lado). Os itens `KING` com lista vazia só servem para definir o símbolo da dama, usado na promoção.

---

## Estrutura do projeto

### Estrutura Checkpoint 1

Estrutura utilizada na primeira implementação, antes da separação em pacotes:

```text
src/
├── Board.java
├── GameManager.java
├── Main.java
├── Movement.java
├── Player.java
├── Rules.java
└── UiManager.java
```

**Compilação — Checkpoint 1:**

```bash
javac -d bin src/*.java
java -cp bin Main
```

### Estrutura Checkpoint 2

```text
├── README.md
├── docs/                  ← diagrama e planejamento
├── games/                 ← jogo_da_velha.json e liga_pontos.json
└── src/
    ├── Main.java
    ├── config/            ← GameConfig e GameLoader
    ├── engine/
    │   ├── board/         ← Board, GridBoard e WallsBoard
    │   ├── core/          ← GameManager, Movement e Player
    │   ├── exceptions/    ← exceções da Engine
    │   └── rules/         ← regras de movimento, turno, vitória e fim
    └── ui/                ← UiManager
```

**Compilação — Checkpoint 2 (PowerShell):**

```powershell
javac -d bin -cp lib\gson-2.11.0.jar (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
java -cp "bin;lib\gson-2.11.0.jar" Main
```

### Estrutura Entrega final

```text
├── README.md
├── docs/                  ← diagrama e planejamento
├── games/                 ← JSON dos jogos (menu lê esta pasta)
├── lib/                   ← gson
└── src/
    ├── Main.java          ← menu e laço principal
    ├── config/            ← GameConfig, GameLoader, ConfigValidator, GameFactory e RuleFactory
    ├── engine/
    │   ├── board/         ← Board, GridBoard e WallsBoard
    │   ├── core/          ← GameManager, GameState, Player, Piece, Position e Direction
    │   ├── movement/      ← Movement e suas subclasses
    │   ├── rules/
    │   │   ├── move/      ← regras de jogada
    │   │   ├── capture/   ← regras de captura
    │   │   ├── promotion/ ← regras de promoção
    │   │   ├── paths/     ← utilitário de caminho diagonal
    │   │   ├── turn/      ← regras de turno
    │   │   ├── win/       ← condições de vitória
    │   │   └── end/       ← condições de encerramento
    │   └── exceptions/    ← exceções da Engine
    └── ui/                ← UiManager
```

A estrutura planejada é uma referência e poderá ser ajustada conforme as responsabilidades das classes forem definidas durante a implementação.

---

## Histórico de desenvolvimento

### Checkpoint 1 — Primeiro jogo

**Jogo implementado:** Liga dos Pontos.

O primeiro checkpoint teve como objetivo desenvolver um jogo funcional em Java, executado pelo terminal, utilizando os conceitos de orientação a objetos estudados na disciplina.

Funcionalidades desenvolvidas:

- Tabuleiro;
- Jogadores;
- Controle de turnos;
- Marcações e paredes;
- Validação de jogadas;
- Condição de vitória;
- Condição de encerramento;
- Execução pelo terminal.

A implementação inicial utilizava classes diretamente relacionadas à execução do Liga dos Pontos.

### Checkpoint 2 — Generalização da Engine

O segundo checkpoint tem como objetivo evoluir a implementação inicial para uma Engine capaz de executar pelo menos dois jogos diferentes a partir de arquivos JSON, compartilhando componentes.

Jogos utilizados como referência:

- Liga dos Pontos;
- Jogo da Velha.

Principais mudanças:

- Separação entre tabuleiro e regras;
- Criação de interfaces para diferentes comportamentos;
- Generalização do controle de turnos;
- Configuração dos jogos por JSON;
- Criação de componentes reutilizáveis;
- Uso de polimorfismo para permitir diferentes implementações.

A arquitetura está sendo reorganizada para que as particularidades de cada jogo sejam representadas por componentes específicos, em vez de ficarem concentradas no `GameManager`.

### Entrega final — Engine completa

A etapa final tem como objetivo concluir uma Engine extensível, capaz de interpretar novas configurações que utilizem comportamentos já suportados, sem alteração do código-fonte.

Entre os objetivos estão:

- [x] Configuração completa dos jogos por JSON;
- [x] Validação das configurações;
- [x] Instanciação dos componentes a partir da configuração;
- [x] Suporte a diferentes tipos de tabuleiro e movimentos;
- [x] Suporte a regras de captura;
- [x] Suporte a condições configuráveis de vitória e encerramento;
- [x] Menu dinâmico para seleção dos jogos;
- [x] Interface genérica pelo terminal;
- [x] Mensagens de erro amigáveis;
- [x] Testes com diferentes configurações;
- [ ] Demonstração de extensibilidade com um jogo surpresa.

---

### Limitações conhecidas

- A captura das Damas é simples e opcional: não há captura múltipla, captura obrigatória nem lei da maioria.
- `ELIMINATION` considera apenas a ausência de peças, não o bloqueio sem jogadas.
- `board.playableCells` (casas escuras das Damas) não está implementado; a Engine ignora o campo.
- Nas Damas, não há empate por repetição ou limite de jogadas.
- O placar só aparece depois que alguém pontua.

## Roadmap

Jogos implementados: 

- Liga dos Pontos;
- Jogo da Velha;
- Connect Four;
- Damas.

A implementação desses jogos deverá aproveitar os componentes existentes sempre que suas mecânicas forem compatíveis.

O objetivo não é criar uma implementação específica para cada jogo, mas ampliar o conjunto de comportamentos suportados pela Engine.

Próximos passos possíveis: captura múltipla e obrigatória nas Damas, casas jogáveis (`playableCells`) e empate por repetição.

---

## Diagrama de classes

### Núcleo da Engine

```mermaid
classDiagram
    class Main
    class UiManager {
        +showBoard(Board, Player[])
        +askMovement(Player, MoveRule) Movement
        +askGameChoice(String[]) int
    }
    class GameLoader {
        +load(String path) GameConfig
    }
    class ConfigValidator {
        +validate(GameConfig)
    }
    class GameConfig
    class GameFactory {
        +create(GameConfig, UiManager) GameManager
    }
    class RuleFactory {
        +createMove(String) MoveRule
        +createTurn(String) TurnRule
        +createWin(WinConfig) WinCondition
        +createEnd(String, WinCondition) EndCondition
        +createCapture(String) CaptureRule
        +createPromotion(String) PromotionRule
    }
    class GameManager {
        +play()
    }
    class GameState {
        -currentPlayerIndex int
        -finished boolean
        -winner Player
        +finish(Player)
    }
    class Player {
        -symbol String
        -id int
        -points int
        -direction Direction
    }
    class Direction {
        <<enumeration>>
        UP
        DOWN
        LEFT
        RIGHT
    }
    class Piece {
        -type String
        -symbol String
    }
    class Position {
        -row int
        -column int
    }
    class Board {
        <<abstract>>
        #matrixOcupied Piece[][]
        +cellExists(Position) boolean
        +getPiece(Position) Piece
        +setPiece(Position, Piece)
        +removePiece(Position)
        +isBoardFull() boolean
        +getBoard() String*
    }
    class GridBoard
    class WallsBoard {
        +setWall(Position, char) List~Position~
        +isWallOcupied(Position, char) boolean
    }
    class Movement {
        <<abstract>>
    }
    class CellMovement
    class ColumnMovement
    class WallMovement
    class PieceMovement

    Main --> UiManager
    Main --> GameLoader
    Main --> GameFactory
    GameLoader --> ConfigValidator
    GameLoader --> GameConfig
    GameFactory --> GameConfig
    GameFactory --> RuleFactory
    GameFactory ..> GameManager : cria
    GameFactory ..> Board : cria
    GameFactory ..> Player : cria

    GameManager o-- Board
    GameManager o-- Player
    GameManager *-- GameState
    GameManager --> UiManager
    GameManager ..> Movement

    Board <|-- GridBoard
    Board <|-- WallsBoard
    Board o-- Piece
    Piece --> Player : dono
    Player --> Direction
    Position ..> Board : endereça

    Movement <|-- CellMovement
    Movement <|-- ColumnMovement
    Movement <|-- WallMovement
    Movement <|-- PieceMovement
    CellMovement --> Position
    WallMovement --> Position
    PieceMovement --> Position
```

### Regras (interfaces e implementações)

```mermaid
classDiagram
    class GameManager

    class MoveRule {
        <<interface>>
        +requiredInputs() List~String~
        +buildMovement(List~String~) Movement
        +isValid(Board, Movement, Player) boolean
        +apply(Board, Movement, Player) boolean
    }
    class CaptureRule {
        <<interface>>
        +isValid(Board, Movement, Player) boolean
        +apply(Board, Movement, Player) boolean
    }
    class PromotionRule {
        <<interface>>
        +apply(Board, Movement, Player)
    }
    class TurnRule {
        <<interface>>
        +nextPlayer(int, int, boolean) int
    }
    class WinCondition {
        <<interface>>
        +getWinner(Board, Player[]) Player
    }
    class EndCondition {
        <<interface>>
        +isGameOver(Board, Player[]) boolean
    }

    class EmptyPositionMove
    class WallOnCellSideMove
    class GravityMove
    class DiagonalMove
    class DraughtsCapture
    class ReachOppositeEndPromotion
    class AlternateTurn
    class ExtraTurnOnScore
    class MostPointsWin
    class AlignmentWin
    class EliminationWin
    class BoardFullEnd
    class WinOrBoardFullEnd
    class WinEnd
    class DiagonalPath {
        +occupiedBetween(Board, Position, Position) List~Position~
    }

    GameManager o-- MoveRule
    GameManager o-- CaptureRule : opcional
    GameManager o-- PromotionRule : opcional
    GameManager o-- TurnRule
    GameManager o-- WinCondition
    GameManager o-- EndCondition

    MoveRule <|.. EmptyPositionMove
    MoveRule <|.. WallOnCellSideMove
    MoveRule <|.. GravityMove
    MoveRule <|.. DiagonalMove
    CaptureRule <|.. DraughtsCapture
    PromotionRule <|.. ReachOppositeEndPromotion
    TurnRule <|.. AlternateTurn
    TurnRule <|.. ExtraTurnOnScore
    WinCondition <|.. MostPointsWin
    WinCondition <|.. AlignmentWin
    WinCondition <|.. EliminationWin
    EndCondition <|.. BoardFullEnd
    EndCondition <|.. WinOrBoardFullEnd
    EndCondition <|.. WinEnd

    WinOrBoardFullEnd o-- WinCondition : composição
    WinEnd o-- WinCondition : composição
    DiagonalMove ..> DiagonalPath
    DraughtsCapture ..> DiagonalPath
```

---

## Referências

- [Board Game Engine — mnbroatch](https://github.com/mnbroatch/board-game-engine)
- [Tabletop Games Framework (TAG)](https://tabletopgames.ai/)
- [boardgame.io](https://github.com/boardgameio/boardgame.io)