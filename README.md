# Pawventure
## Sobre o jogo
- Action RPG com Co-op local, em tempo real e batalha em tempo real [ou híbrido(aventura com batalhas de turnos)];
- Multiplayer de 2 jogadores;
- Inspirações: The Legend of Zelda 1986 e Chrono Trigger 1995;
## História
Pawventure acompanha dois heróis (ou guerreiro, ou ladino, ou mago) em uma jornada épica para recuperar o Osso Sagrado e restaurar a harmonia do Reino do Bosque. 
Sauron, o lorde das sombras, roubou o Osso Sagrado com o objetivo de mergulhar o Reino do Bosque no medo e escuridão. Então, os heróis partem na jornada de enfrentar os pássaros roxos e resgatar o Osso Sagrado.
## Personagens
### Guerreiro
- Nome: Théo
- Descrição: carrega uma espada e um escudo.
- Modifica qual regra: tem um coração de vida a mais que as outras classes, totalizando 3 corações.
### Ladino
- Nome: Tobias
- Descrição: usa uma bandana no pescoço.
- Modifica qual regra: abre portas sem necessidade de chave.
### Mago
- Nome: Tito
- Descrição: usa capa e chapéu de mago.
- Modifica qual regra: devido a sua magia, se move mais rapidamente, tem 6 de velocidade enquanto os outros tem 4,
## Batalhas (em desenvolvimento)
### Se for por turno:
- Por turno;
- Fluxo geral:
  1. No mapa, o jogador entra no raio do monstro e a batalha começa;
  2. O mundo congela, o "modo batalha" assume;
  3. Ordem dos turnos: P1, P2, monstro = {n1, n2,...,nk}, repete;
     - Na vez do P1: só as teclas de P1 funcionam;
     - Na vez do P2: só as teclas de P2 funcionam;
     - A classe controle decidirá o input que será lido na batalha.
  4. A batalha termina em vitória, derrota ou fuga;
  5. 3 possibilidades de desfecho:
     - VITÓRIA: remove o monstro do mapa;
     - DERROTA: game-over se pelo menos 1 jogador tiver com hp = 0;
     - FUGA: se a fuga for um SUCESSO, o player que escolheu a fuga pula pra fora do raio do monstro junto com o outro player.
 ### Se for batalha em tempo real:
 - Os players entram no range de alcance do adversário e o mesmo começa a persegui-los até certa distância, enquanto infringe ataques à eles. Os players podem apertar as teclas e infringir golpes no adversário, se for mago os ataques são à distância, se não são corpo à corpo.
## Regras
## Bibliografia
- [Tutorial RPG 2D em JAVA do RyiSnow](https://youtube.com/playlist?list=PL_QPQmz5C6WUF-pOQDsbsKbaBZqXj4qSq&si=s22RolsmwNI_xt8S);
