# Coloris

[![CodeFactor](https://www.codefactor.io/repository/github/danijelaskov/coloris/badge/master)](https://www.codefactor.io/repository/github/danijelaskov/coloris/overview/master)
![Build with Gradle](https://github.com/DanijelAskov/coloris/actions/workflows/gradle.yml/badge.svg)

![Gameplay demonstration](demo/gameplay.gif)

> Fork acadêmico (MS16SW) do [Coloris de Danijel Askov](https://github.com/DanijelAskov/coloris).
> A seção **Alterações da equipe** documenta tudo o que foi desenvolvido sobre o projeto original.
> As seções em inglês mais abaixo são o README original.

## Alterações da equipe

Cada funcionalidade foi desenvolvida numa branch própria e integrada à `master` por pull request, entre novembro e dezembro de 2026.

### Visão geral

| PR | Branch | Funcionalidade | Autoria |
|---|---|---|---|
| #2 | `feature/botao-de-pausar` | Pausar e retomar a partida | Dariely Krefta |
| #3 | `feature/menu-inicial` | Menu inicial e tela de controles | Davi Conrado |
| #4 | `melhoriafaseporscore-karol` | Níveis com meta de pontos e tela de vitória | Karol |
| #5, #6, #7 | `feature/botao-tirar-musica` | Botão de ligar/desligar a música | Gabriel Colombo |
| #8 | `feature/reiniciar-menu` | Botão de reiniciar a partida | Luiz Maronezi |
| #9 | `feature/alternar-peca` | Trocar a peça atual pela próxima | Gabriel Colombo |
| #10 | `feature/alterar-cor-pecas` | Cores dos blocos personalizáveis | Gabriel Colombo |
| #11 | `feature/fullscreen` | Tela cheia | Dariely Krefta |
| #12 | `feature/linha-limite` | Linha limite neon no poço | Luiz Maronezi |
| #13 | `feature/lista-de-score` | Lista de pontuações e botão MENU | Luiz Maronezi |
| #14 | `Aumentar-quantida-de-blocos` | Dificuldade crescente por nível | Karol |
| #15 | `feature/identificacao-ao-terminar` | Nome do jogador e ranking | Davi Conrado |
| #16 | `feature/legenda-atalhos` | Legenda completa de atalhos | Davi Conrado |
| — | `feature/backgorund-diferente-ao-passar-de-nivel` | Fundo diferente por nível e ajustes de tela | Gabriel Colombo |
| — | `feature/modo-dois-jogadores` | Modo 2 jogadores local | Equipe |

As branches dos PRs #4 e #14 não seguem o padrão `feature/...`, mas também são funcionalidades e entraram por PR como as demais.

### Detalhes por funcionalidade

#### Pausa: `feature/botao-de-pausar` (PR #2)
- <kbd>P</kbd> pausa e retoma a partida: o jogo congela, a música pausa e aparece "PAUSED" sobre o poço.
- Os comandos da peça ficam bloqueados enquanto o jogo está pausado ou terminado.
- **Alterado:** `Coloris`. O PR também atualizou o `build.gradle` (plugin JavaFX 0.1.0 e JavaFX 21.0.5; o JavaFX voltou para a versão 20 no PR #12).

#### Menu inicial e tela de controles: `feature/menu-inicial` (PR #3)
- O jogo passa a abrir num menu com PLAY, CONTROLS e EXIT, com o logo na horizontal e uma faixa de blocos coloridos. A navegação é pelas setas e <kbd>Enter</kbd>/<kbd>Espaço</kbd>, ou pelo mouse.
- A tela CONTROLS mostra os comandos com as teclas desenhadas.
- **Criado:** `GameMenu` (painel com opções), `MenuOption`, `ControlsPanel`, `KeyCap`.
- **Alterado:** `Coloris` (a partida só é criada ao escolher PLAY), `GameLogo` (orientação horizontal), `LabeledValue`.

#### Níveis com meta de pontos: `melhoriafaseporscore-karol` (PR #4)
- Novo painel LEVEL acima do SCORE.
- Metas de 30, 50 e 80 pontos. Ao atingir a meta, todos os blocos explodem, o poço é limpo, o score volta a zero e o nível sobe.
- Ao bater a meta do nível 3, a partida termina com a tela "YOU WIN!".
- **Alterado:** `GameLogic` (metas, `clearWellAndRestart`, `resetWell`, `isGameWon`), `Coloris` (painel LEVEL e tela de vitória), `LabeledValue` (quantidade de dígitos configurável).

#### Botão de música: `feature/botao-tirar-musica` (PRs #5, #6 e #7)
- Botão "MUSIC: ON/OFF" no canto inferior direito de todas as telas, acionado pelo mouse ou por <kbd>Enter</kbd>/<kbd>Espaço</kbd> quando está em foco. A escolha vale até fechar o jogo.
- O PR #5 subiu por engano arquivos compilados (`bin/`), logs de falha da JVM e uma classe que não fazia parte da funcionalidade. Ele foi revertido no PR #6 e refeito sem esses arquivos no PR #7.
- **Criado:** `MusicToggle`. **Alterado:** `Coloris`.

#### Reiniciar: `feature/reiniciar-menu` (PR #8)
- Botão RESTART ao lado do botão de música durante a partida: começa uma partida nova do zero.
- **Criado:** `RestartButton`. **Alterado:** `Coloris`.

#### Trocar peça: `feature/alternar-peca` (PR #9)
- <kbd>C</kbd> troca as cores da peça que está caindo com as da próxima peça. A troca pode ser feita uma vez por peça.
- **Alterado:** `GameLogic` (`swapFallingBlockWithNextBlock`), `Coloris`, `ControlsPanel` (linha SWITCH BLOCK), `KeyCap` (teclas com letra).

#### Cores personalizadas: `feature/alterar-cor-pecas` (PR #10)
- Nova opção CUSTOM BLOCKS no menu, com os 5 quadrados das cores em jogo. Clicar num quadrado passa para a próxima cor disponível (são 10, sem repetir entre os quadrados), e SAVE grava a escolha.
- Novas cores disponíveis: laranja, verde-escuro, azul-escuro, roxo e lima.
- A paleta escolhida fica salva entre execuções, nas *Preferences* do Java (no Windows, ficam no registro do usuário).
- **Criado:** `CustomBlocksPanel`. **Alterado:** `Square` (paleta ativa, novas cores e nomes de exibição), `Coloris`.

#### Tela cheia: `feature/fullscreen` (PR #11)
- <kbd>F</kbd> alterna a tela cheia em qualquer tela. O conteúdo é ampliado mantendo a proporção, e o fundo de estrelas ocupa a tela inteira.
- Antes do PR, duas tentativas foram commitadas direto na `master` e revertidas.
- **Alterado:** `Coloris` (`viewportRoot`, `scaledContent`, `updateViewportScale`), `Universe` (`resizeTo`).

#### Linha limite: `feature/linha-limite` (PR #12)
- Linha neon amarela, pulsando, na altura da marca de fim de jogo do poço.
- **Alterado:** `Well`. O PR também voltou o JavaFX para a versão 20 no `build.gradle`.

#### Lista de pontuações e MENU: `feature/lista-de-score` (PR #13)
- Nova opção SCORES no menu, com as últimas 10 partidas (nível e pontos).
- Botão MENU e <kbd>Esc</kbd> durante a partida voltam ao menu principal.
- As pontuações ficam salvas nas mesmas *Preferences* das cores personalizadas.
- **Alterado:** `Coloris`.

#### Dificuldade por nível: `Aumentar-quantida-de-blocos` (PR #14)
- A cada nível, o jogo exige sequências maiores e a linha limite desce, deixando menos espaço no poço:

  | Nível | Meta | Sequência mínima da mesma cor | Casas destruídas de uma vez para remover a linha de baixo | Linhas do topo que encerram o jogo |
  |---|---|---|---|---|
  | 1 | 30 | 3 | 5 | 1 |
  | 2 | 50 | 4 | 6 | 2 |
  | 3 | 80 | 5 | 7 | 3 |

- A linha neon e as marcas amarelas nas laterais do poço acompanham o limite de cada nível.
- Correção: quando a pilha chega ao topo e a peça não tem onde pousar, o jogo agora termina corretamente.
- **Alterado:** `GameLogic` (`requiredSequenceLength`, `applyLevelDifficulty`), `SquareMatrix` (quantidade de linhas da zona de fim de jogo), `Well` (`updateLimitLine`).

#### Nome do jogador e ranking: `feature/identificacao-ao-terminar` (PR #15)
- Ao fim da partida, com derrota ou vitória, aparece o painel ENTER NAME para um nome de 3 letras. Dá para digitar as letras ou escolher com as setas.
- A tela de pontuações vira HIGH SCORES: um ranking de 10 posições ordenado por nível e depois por pontos, com a nova entrada destacada em amarelo.
- Se o jogador sair sem confirmar o nome (<kbd>Esc</kbd>, MENU, RESTART ou fechando a janela), a pontuação é salva mesmo assim.
- Pontuações salvas no formato antigo, sem nome, aparecem como "---".
- **Criado:** pacote `scores` (`ScoreBoard`, `ScoreEntry`) e `NameEntryPanel`. **Alterado:** `Coloris`.

#### Legenda de atalhos: `feature/legenda-atalhos` (PR #16)
- A tela CONTROLS passa a ter duas seções, GAME e MENU, incluindo <kbd>P</kbd>, <kbd>Esc</kbd>, <kbd>Enter</kbd> e <kbd>F</kbd>.
- **Alterado:** `ControlsPanel`, `KeyCap`, `Coloris` (altura do painel).

#### Modo 2 jogadores: `feature/modo-dois-jogadores`
- Nova opcao 2 PLAYERS no menu. A partida usa uma janela de 1000x650 com dois pocos, pontuacoes P1/P2 e previews ao lado de cada pouco.
- P1 usa A/D para mover, W para girar cores, S para acelerar e Q para trocar a peca. P2 usa as setas para mover/girar/acelerar e SHIFT para trocar a peca.
- Os dois jogadores recebem a mesma sequencia de pecas. Pausa, reinicio, MENU/ESC e tela cheia com F continuam disponiveis.
- Quando um jogador morre, o outro vence. Se os dois morrem no mesmo frame, vence quem tem mais pontos; empate mostra DRAW. Os dois scores finais aparecem sem salvar ranking.
- **Criado:** `PlayerSession`, `GameMode`, `PieceSequence`, `startVersusGame`, modo de partida atualizado em `Coloris`.

### Concluido: `feature/backgorund-diferente-ao-passar-de-nivel`

Implementacao concluida.

- O modo versus passou a usar uma area logica de 1000x700, enquanto menu e modo solo continuam em 700x650.
- Os dois pocos ficam separados e com base totalmente visivel, os rotulos PLAYER 1 e PLAYER 2 ficam acima de cada poco e os controles ficam centralizados na coluna entre os placares.
- A tela CONTROLS foi compactada: manteve uma unica coluna, reduziu o espacamento e passou a mostrar uma tabela do modo 2 PLAYERS com PLAYER 1 e PLAYER 2 lado a lado.
- PAUSE usa a tecla P e a troca do P2 usa SHIFT. A tela final do versus usa faixa preta mais alta e opaca, titulo colorido pelo vencedor e scores finais abaixo do titulo.
- **Alterado:** `Coloris` (dimensoes logicas, layout do versus e tela final), `ControlsPanel` (tabela de atalhos compacta).

### Branches não integradas
- `feature/criar-botao-reiniciar` (Luiz Maronezi): primeira versão do botão de reiniciar, substituída pela `feature/reiniciar-menu` (PR #8).
- `origin/feature/fullscreen`, commit "responsividade tela" (Dariely Krefta): removia a recriação da cena, mas ficou fora do PR #11.
- `feature/tela-cheia` e `feature/correcao-fullscreen`: não têm commits além do que já está na `master`.
- `refatoracao-dariely`, `refatoracao-davi`, `refatoracao-gabriel`, `refatoracao-karolini` e `refatoracoes-luiz`: exercícios de refatoração sobre o código original, que não entraram na `master`.

### Controles

| Onde | Tecla | Ação |
|---|---|---|
| Partida | <kbd>←</kbd> <kbd>→</kbd> | Mover a peça |
| Partida | <kbd>↑</kbd> | Girar as cores da peça |
| Partida | <kbd>↓</kbd> | Acelerar a queda |
| Partida | <kbd>C</kbd> | Trocar a peça pela próxima (uma vez por peça) |
| Partida | <kbd>P</kbd> | Pausar ou retomar |
| Partida | <kbd>Esc</kbd> | Voltar ao menu |
| Menus | <kbd>↑</kbd> <kbd>↓</kbd> | Navegar entre as opções |
| Menus | <kbd>Enter</kbd> ou <kbd>Espaço</kbd> | Escolher a opção |
| Menus | <kbd>Esc</kbd> | Voltar |
| Fim de partida | Letras, <kbd>↑</kbd> <kbd>↓</kbd> e <kbd>←</kbd> <kbd>→</kbd> | Escrever o nome |
| Fim de partida | <kbd>Enter</kbd> | Confirmar o nome e ver o ranking |
| Partida e menus | <kbd>F</kbd> | Alternar tela cheia |

Com o mouse, também dá para usar as opções dos menus e os botões RESTART, MENU e MUSIC.

### Como rodar

O Gradle 7.3 do wrapper só roda até o Java 17. Se o Java padrão da máquina for mais novo, aponte o `JAVA_HOME` para um JDK 17:

```powershell
# Windows (PowerShell)
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"; .\gradlew run
```

O `build.gradle` não define a codificação dos fontes, então no Windows o compilador lê os arquivos como windows-1252. Comentários com acentos comuns compilam normalmente, mas algumas maiúsculas acentuadas, como "Á" e "Í", quebram a compilação. Para evitar isso, dá para adicionar `compileJava.options.encoding = 'UTF-8'` ao `build.gradle`.

## Inspiration

A 2D JavaFX application inspired by *Coloris*, a single-player puzzle video game, that was originally released in 1990, for *Commodore Amiga* family of personal computers.

## Setup

This project contains an embedded [Gradle](https://docs.gradle.org/current/userguide/userguide.html) to build the project. 
From the command line, run `gradlew run` (Windows) or `./gradlew run` (macOS and Linux) to download the Gradle wrapper and dependencies, compile the code, and launch the game.

## Gameplay

The gameplay bears resemblance to *Tetris* and *Columns*: blocks, consisting of three randomly colored squares, fall from the top of the screen to a well.
**Orientation** of the blocks **cannot be changed**, but the squares within them can be **shifted circularly** (<kbd>↑</kbd> navigation key).
The falling block **can be moved horizontally** in both directions (<kbd>←</kbd> and <kbd>→</kbd> navigation keys), and its falling **can be sped up** (<kbd>↓</kbd> navigation key).
Once the block hits bottom of the well, or another block, the following rule is applied: if **three or more** squares of the **same** color are **adjacent**, they **disappear**, blocks **above** them **fall down**, which **may trigger a chain reaction**. If five or more squares disappear, bottom row disappears, regardless of colors of the squares within it.

## Fonts and audio

Font used for the game logo, *game over* label and *score* label can be found [here](https://www.dafont.com/computerfont.font).
*Score counter* font can be found [here](https://www.dafont.com/digital-7.font).
Audio was extracted from [this YouTube video](https://www.youtube.com/watch?v=BLX5HAIlRLs&feature=youtu.be&t=9m15s).

## Note to the reader of this README

If you have any question, suggestion or collaboration offer, please feel free to [contact me](mailto:danijel.askov@gmail.com).
**If you find this repository useful, please consider starring it!**
