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
| Checkpoint 2 — Generalização da Engine | 25/11 | 🚧 Em andamento |
| Entrega final | 07/12 | ⏳ Não iniciada |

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

Isso significa que os jogos compartilham componentes e comportamentos, diferenciando-se pelas configurações e pelas implementações de regras utilizadas.

---

## Como executar

A Engine será executada pelo terminal.

Ao iniciar o programa, será exibido um menu com os jogos encontrados na pasta `games/`. O usuário poderá selecionar qual partida deseja jogar ou encerrar o programa.

O menu deverá identificar automaticamente os arquivos `.json` disponíveis, sem exigir que os nomes dos jogos sejam cadastrados manualmente no código.

Após selecionar um jogo, a Engine carregará e validará sua configuração, criará os componentes necessários e iniciará a partida.

Ao terminar, o usuário poderá voltar ao menu para selecionar outro jogo.

*Os comandos de compilação e execução serão adicionados após a definição da estrutura final de dependências.*

---

## Como a Engine funciona

A arquitetura separa a configuração do jogo, a criação dos objetos e a execução da partida.

O fluxo geral previsto para a versão final é:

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

### 4. Instanciação dos componentes

A `GameFactory` será responsável por criar os objetos necessários para a partida com base nas informações validadas.

Isso inclui o tabuleiro, os jogadores, as peças, os movimentos e as regras correspondentes.

A escolha dos componentes deverá respeitar a compatibilidade entre eles. Por exemplo, um jogo baseado na colocação de paredes deverá utilizar um tabuleiro e um tipo de movimento que suportem essa mecânica.

### 5. Execução da partida

O `GameManager` será responsável por coordenar a partida.

De maneira geral, o fluxo de uma jogada será:

1. Identificar o jogador da vez;
2. Receber uma ação pela interface;
3. Verificar se o movimento é válido;
4. Aplicar o movimento ao tabuleiro;
5. Processar os efeitos da jogada, como capturas ou pontuação;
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

O tipo é um texto, e não um `enum`, porque vem do arquivo JSON: assim, um tipo novo não exige alterar o código. O `GameLoader` valida o texto e lança `InvalidConfigurationException` para tipos inexistentes.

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
| `MoveRule` | Validar e aplicar movimentos |
| `TurnRule` | Determinar o próximo jogador |
| `CaptureRule` | Definir e processar capturas |
| `WinCondition` | Identificar o vencedor |
| `EndCondition` | Determinar se a partida terminou |

As implementações dessas regras poderão ser reutilizadas por diferentes jogos.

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
| `board.playableCells` | não | Casas em que é possível jogar. Se omitido, todas. | `DARK` (WIP: lido, mas ainda não usado pela Engine). |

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

> **Importante:** o exemplo do Jogo da Velha representa o formato atualmente utilizado. O formato completo será atualizado para incluir os dados necessários aos demais jogos, como tipos de tabuleiro, peças, movimentos e posições iniciais.

---

## Estrutura do projeto

### Estrutura inicial — Checkpoint 1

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

### Estrutura atual — Checkpoint 2

```text
giuliasme-boardgame_engine/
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

### Estrutura planejada — Entrega final

```text
giuliasme-boardgame_engine/
├── README.md
├── docs/                  ← diagrama e planejamento
├── games/                 ← JSON dos quatro jogos previstos
└── src/
    ├── Main.java
    ├── config/            ← GameConfig, GameLoader, GameFactory e ConfigValidator
    ├── engine/
    │   ├── board/         ← Board, GridBoard e WallsBoard
    │   ├── core/          ← GameManager, GameState, Player e Position
    │   ├── piece/         ← abstração Piece e tipos específicos
    │   ├── movement/      ← Movement e tipos específicos de ação
    │   ├── rules/
    │   │   ├── move/      ← regras de movimentação
    │   │   ├── turn/      ← regras de turno
    │   │   ├── capture/   ← regras de captura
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

- [x] Tabuleiro;
- [x] Jogadores;
- [x] Controle de turnos;
- [x] Marcações e paredes;
- [x] Validação de jogadas;
- [x] Condição de vitória;
- [x] Condição de encerramento;
- [x] Execução pelo terminal.

A implementação inicial utilizava classes diretamente relacionadas à execução do Liga dos Pontos.

### Checkpoint 2 — Generalização da Engine

O segundo checkpoint tem como objetivo evoluir a implementação inicial para uma Engine capaz de executar pelo menos dois jogos diferentes a partir de arquivos JSON, compartilhando componentes.

Jogos utilizados como referência:

- Liga dos Pontos;
- Jogo da Velha.

Principais mudanças planejadas e iniciadas:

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

- [ ] Configuração completa dos jogos por JSON;
- [ ] Validação das configurações;
- [ ] Instanciação dos componentes a partir da configuração;
- [ ] Suporte a diferentes tipos de tabuleiro e movimentos;
- [ ] Suporte a regras de captura;
- [ ] Suporte a condições configuráveis de vitória e encerramento;
- [ ] Menu dinâmico para seleção dos jogos;
- [ ] Interface genérica pelo terminal;
- [ ] Mensagens de erro amigáveis;
- [ ] Testes com diferentes configurações;
- [ ] Demonstração de extensibilidade com um jogo surpresa.

---

## Roadmap

Jogos previstos para orientar a evolução da Engine:

- Liga dos Pontos;
- Jogo da Velha;
- Connect Four;
- Damas.

A implementação desses jogos deverá aproveitar os componentes existentes sempre que suas mecânicas forem compatíveis.

O objetivo não é criar uma implementação específica para cada jogo, mas ampliar o conjunto de comportamentos suportados pela Engine.

---

## Diagrama de classes

O diagrama de classes será atualizado conforme a arquitetura da Engine for consolidada.

Arquivo previsto: `docs/diagrama/`.

---

## Referências

- [Board Game Engine — mnbroatch](https://github.com/mnbroatch/board-game-engine)
- [Tabletop Games Framework (TAG)](https://tabletopgames.ai/)
- [boardgame.io](https://github.com/boardgameio/boardgame.io)