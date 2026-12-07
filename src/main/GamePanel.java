package main;

import entity.Entity;
import entity.Player1;
import entity.Player2;
import object.OBJ_Heart;
import tile.TileManager;
import object.SuperObject;

import javax.swing.JPanel;
import javax.imageio.ImageIO; // IMPORTANTE PARA O GIF
import java.awt.Dimension;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException; // IMPORTANTE PARA O TRY-CATCH

public class GamePanel extends JPanel implements Runnable{
    //SCREEN SETTINGS(16x16 pixels):
    final int originalTitleSize = 16;//16x16 title: tamanho default
    final int scale = 3;//reajustar a escala do pixel pra nao ficar minusculo na tela
    public final int tileSize = originalTitleSize * scale;//48x48 pixels: 3*16
    public final int maxScreenCol = 16;//alteração Largura: 16 × 48 = 768 pixels.
    public final int maxScreenRow = 12;//alteraçãoAltura: 12 × 48 = 576 pixels.

    //TAMANHO DO PERSONAGEM (32x32 pixels)
    public final int originalCharSize = 32;//precisa ser public pra acessar de outro package
    public final int charSize = originalCharSize * scale;//32*3 = 96 pixels na tela pro charracter

    // TAMANHO DA TELA DO JOGO:
    public final int screenWidth = tileSize * maxScreenCol;
    public final int screenHeight = tileSize * maxScreenRow;

    //WORLD SETTINGS
    public final int maxWorldCol = 50;
    public final int maxWorldRow = 50;
    //Usado para a câmera:
    public final int worldWidth = tileSize * maxWorldCol;
    public final int worldHeight = tileSize * maxWorldRow;

    public int cameraX;
    public int cameraY;

    //FPS
    int FPS = 60;

    //SYSTEM
    TileManager tileM = new TileManager(this);
    public KeyHandlerP1 keyP1 = new KeyHandlerP1(this);
    public KeyHandlerP2 keyP2 = new KeyHandlerP2(this);
    Sound music = new Sound();
    Sound sound = new Sound();
    public CollisionChecker collisionCheck = new CollisionChecker(this);
    public AssetSetter aSetter = new AssetSetter(this);
    public UI ui = new UI(this);
    Thread gameThread;

    //ENTITY & OBJECT
    public Player1 player1 = new Player1(this, keyP1);
    public Player2 player2 = new Player2(this, keyP2);
    public SuperObject obj[] = new SuperObject[10];//podemos apresentar(display) até 10 objs ao msm tempo
    public Entity npc[] = new Entity[10];
    public OBJ_Heart heart = new OBJ_Heart(this);
    //GAME STATE
    public int gameState;
    public final int titleState = 0;
    public final int playState = 1;
    public final int pauseState = 2;
    public final int dialogueState = 3;

    // BACKGROUND E MENU
    public BufferedImage titleBackground;
    public int menuSelection = 0; // 0 = Guerreiro, 1 = Ladino, 2 = Mago
    public String selectedCharacter = "Guerreiro";

    // Variáveis do Menu
    public int turnToSelect = 1; // 1 = Vez do Player 1, 2 = Vez do Player 2

    public int menuSelectionP1 = 0; // 0 = Guerreiro, 1 = Ladino, 2 = Mago
    public int menuSelectionP2 = 0;

    public String selectedCharacterP1 = "Guerreiro";
    public String selectedCharacterP2 = "Ladino";


    //CONSTRUTOR DO GamePanel
    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));//define o tamanho dessa classe JPanel
        this.setBackground(Color.black);//cor de fundo da tela default
        this.setDoubleBuffered(true);//se true, todo o desenho deste componente vai ficar offscreen painting buffer meaning
        this.addKeyListener(keyP1);
        this.addKeyListener(keyP2);
        this.setFocusable(true);//com isso, GamePanel "foca" em receber tecla (key input)

        // --- CARREGANDO O IMAGEM DE FUNDO DO MENU ---
        try {
            titleBackground = ImageIO.read(getClass().getResourceAsStream("/menu/pawventure.jpg"));
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Erro: não foi possível carregar a IMAGEM do menu. Verifique o caminho /menu/pawventure.jpg");
        }
    }
    
    public void setupGame (){
        aSetter.setObject();
        aSetter.setNPC();
        playMusic(0);
        // AGORA O JOGO COMEÇA NA TELA DE TÍTULO, NÃO DIRETO NO JOGO
        gameState = titleState; //gameState = playState;
    }
    
    //INICIALIZANDO A THREAD
    public void startGameThread() {
        //passando a classe GamePanel para esse(this) construtor
        gameThread = new Thread(this);//"this" é o Runnable
        gameThread.start();//cria a thread e chama run()
    }
    @Override
    public void run(){ //esse run() roda na thread criada("gameThread")
        double drawInterval = 1000000000/FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        long timer = 0;
        int drawCount = 0;

        while(gameThread != null){
            currentTime = System.nanoTime();

            delta += (currentTime - lastTime) / drawInterval;
            timer += (currentTime - lastTime);
            lastTime = currentTime;

            if(delta >= 1){
                update();
                repaint();
                delta--;
                drawCount++;
            }
            if(timer >= 1000000000){
                System.out.println("FPS:" + drawCount);
                drawCount = 0;
                timer = 0;
            }
        }
    }

    //1. metodo UPDATE INFORMATION
    public void update(){
        // --- LOGICA DA TELA DE TÍTULO (MENU) ---
        if (gameState == titleState) {
            // --- VEZ DO PLAYER 1 ESCOLHER ---
            if (turnToSelect == 1) {
                if (keyP1.upPressed) {
                    menuSelectionP1--;
                    if (menuSelectionP1 < 0) menuSelectionP1 = 2;
                    keyP1.upPressed = false;
                }
                if (keyP1.downPressed) {
                    menuSelectionP1++;
                    if (menuSelectionP1 > 2) menuSelectionP1 = 0;
                    keyP1.downPressed = false;
                }

                // Confirma a escolha do P1 (Tecla "1" ou Enter)
                if (keyP1.onePressed) {
                    if (menuSelectionP1 == 0) selectedCharacterP1 = "Guerreiro";
                    if (menuSelectionP1 == 1) selectedCharacterP1 = "Ladino";
                    if (menuSelectionP1 == 2) selectedCharacterP1 = "Mago";

                    turnToSelect = 2; // Passa a vez para o P2
                    keyP1.onePressed = false;
                }
            }

            // --- VEZ DO PLAYER 2 ESCOLHER ---
            else if (turnToSelect == 2) {
                if (keyP2.upPressed) {
                    menuSelectionP2--;
                    if (menuSelectionP2 < 0) menuSelectionP2 = 2;
                    keyP2.upPressed = false;
                }
                if (keyP2.downPressed) {
                    menuSelectionP2++;
                    if (menuSelectionP2 > 2) menuSelectionP2 = 0;
                    keyP2.downPressed = false;
                }

                // Confirma a escolha do P2 (Tecla Enter)
                if (keyP2.enterPressed) {
                    if (menuSelectionP2 == 0) selectedCharacterP2 = "Guerreiro";
                    if (menuSelectionP2 == 1) selectedCharacterP2 = "Ladino";
                    if (menuSelectionP2 == 2) selectedCharacterP2 = "Mago";

                    // Aplica os personagens escolhidos
                    player1.setCharacter(selectedCharacterP1);
                    player2.setCharacter(selectedCharacterP2);

                    // Reseta posições
                    player1.setDefaultValues();
                    player2.setDefaultValues();

                    // Começa o jogo!
                    gameState = playState;

                    // Limpa teclas
                    keyP2.enterPressed = false;
                    turnToSelect = 1; // Reseta para o próximo jogo
                }
            }
//            // Navegação (Cima)
//            if (keyP1.upPressed) {
//                menuSelection--;
//                if (menuSelection < 0) menuSelection = 2; // Volta pro Mago
//                keyP1.upPressed = false;
//            }
//            // Navegação (Baixo)
//            if (keyP1.downPressed) {
//                menuSelection++;
//                if (menuSelection > 2) menuSelection = 0; // Volta pro Guerreiro
//                keyP1.downPressed = false;
//            }
//
//            // Confirmação (Enter ou a tecla "one" do P1)
//            if (keyP1.onePressed) {
//                if (menuSelection == 0) selectedCharacter = "Guerreiro";
//                if (menuSelection == 1) selectedCharacter = "Ladino";
//                if (menuSelection == 2) selectedCharacter = "Mago";
//
//                // Aplica a escolha nos players
//                player1.setCharacter(selectedCharacter);
//                player2.setCharacter(selectedCharacter); // Se quiser um menu separado pro P2, pode mudar depois
//
//                // Reseta posições
//                player1.setDefaultValues();
//                player2.setDefaultValues();
//
//                // Começa o jogo!
//                gameState = playState;
//
//                // Limpa as teclas para não bugar ao entrar no jogo
//                keyP1.onePressed = false;
//            }
        }
        // --- LOGICA DO JOGO (PLAYSTATE) ---
        if(gameState == playState){
            // PLAYER 1
            player1.update();

            // CÂMERA
            cameraX = player1.worldX + charSize / 2;
            cameraY = player1.worldY + charSize / 2;

            cameraX = Math.max(screenWidth / 2,
                    Math.min(cameraX, worldWidth - screenWidth / 2));

            cameraY = Math.max(screenHeight / 2,
                    Math.min(cameraY, worldHeight - screenHeight / 2));

            limitPlayer1ToScreen();

            // PLAYER 2
            player2.update();
            // TELETRANSPORTE DO PLAYER 2 PARA PERTO DO PLAYER 1
            if (keyP2.teleportPressed) {
                player2.worldX = player1.worldX + charSize/6;
                player2.worldY = player1.worldY;

                keyP2.teleportPressed = false;
            }

            limitPlayer2ToScreen();

            // NPC
            for(int i = 0; i < npc.length; i++){
                if(npc[i] != null){
                    npc[i].update();
                }
            }
        }
    }

    private void limitPlayer2ToScreen(){
        int minX = cameraX - screenWidth / 2;
        int maxX = cameraX + screenWidth / 2 - charSize;
        int minY = cameraY - screenHeight / 2;
        int maxY = cameraY + screenHeight / 2 - charSize;

        player2.worldX = Math.max(minX, Math.min(player2.worldX, maxX));
        player2.worldY = Math.max(minY, Math.min(player2.worldY, maxY));
    }

    private void limitPlayer1ToScreen(){
        int minX = cameraX - screenWidth / 2;
        int maxX = cameraX + screenWidth / 2 - charSize;
        int minY = cameraY - screenHeight / 2;
        int maxY = cameraY + screenHeight / 2 - charSize;

        player1.worldX = Math.max(minX, Math.min(player1.worldX, maxX));
        player1.worldY = Math.max(minY, Math.min(player1.worldY, maxY));
    }

    // 2. METODO DRAW THE SCREEN
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // DEBUG (Início)
        long drawStart = 0;
        if (keyP1.checkDrawTime || keyP2.checkDrawTime) {
            drawStart = System.nanoTime();
        }

        // --- TELA DE MENU (TÍTULO) ---
        if (gameState == titleState) {
            // Desenha a imagem de fundo
            if (titleBackground != null) {
                g2.drawImage(titleBackground, 0, 0, screenWidth, screenHeight, null);
            } else {
                g2.setColor(Color.black);
                g2.fillRect(0, 0, screenWidth, screenHeight);
            }

            // CONFIGURAÇÃO DA FONTE
            g2.setFont(new java.awt.Font("Courier New", java.awt.Font.BOLD, 30));

            // --- MENU DO PLAYER 1 (Esquerda) ---
            // 1. Desenha a sombra preta
            g2.setColor(Color.BLACK);
            g2.drawString("P1 - Guerreiro", 103, 383);
            g2.drawString("P1 - Ladino", 103, 443);
            g2.drawString("P1 - Mago", 103, 503);

            // 2. Desenha o texto branco por cima
            g2.setColor(Color.WHITE);
            g2.drawString("P1 - Guerreiro", 100, 380);
            g2.drawString("P1 - Ladino", 100, 440);
            g2.drawString("P1 - Mago", 100, 500);

            // --- MENU DO PLAYER 2 (Direita) ---
            // 1. Sombra preta
            g2.setColor(Color.BLACK);
            g2.drawString("P2 - Guerreiro", 503, 383);
            g2.drawString("P2 - Ladino", 503, 443);
            g2.drawString("P2 - Mago", 503, 503);

            // 2. Texto branco
            g2.setColor(Color.WHITE);
            g2.drawString("P2 - Guerreiro", 500, 380);
            g2.drawString("P2 - Ladino", 500, 440);
            g2.drawString("P2 - Mago", 500, 500);


            // --- SETINHAS DE SELEÇÃO ---
            g2.setFont(new java.awt.Font("Courier New", java.awt.Font.BOLD, 35)); // Deixa a seta um pouco maior

            // Seta do P1
            if (turnToSelect == 1) {
                g2.setColor(Color.BLUE); // Coloquei azul para combinar com a sua print, mas pode ser amarelo/vermelho
                int cursorY1 = 380 + (menuSelectionP1 * 60); // Começa no 380 e pula de 60 em 60
                g2.drawString(">", 60, cursorY1);
            } else {
                g2.setColor(Color.GREEN);
                int cursorY1 = 380 + (menuSelectionP1 * 60);
                g2.drawString("-", 60, cursorY1);
            }

            // Seta do P2
            if (turnToSelect == 2) {
                g2.setColor(Color.BLUE);
                int cursorY2 = 380 + (menuSelectionP2 * 60);
                g2.drawString(">", 450, cursorY2); // Puxei um pouquinho para a esquerda pra não colar na borda
            }
        }
        // --- TELA DO JOGO (PLAYSTATE) ---
        else {
            tileM.draw(g2); // Chão

            // OBJECTS
            for (int i = 0; i < obj.length; i++) {
                if (obj[i] != null) {
                    obj[i].draw(g2, this);
                }
            }

            // NPC
            for (int i = 0; i < npc.length; i++) {
                if (npc[i] != null) {
                    npc[i].draw(g2);
                }
            }

            // PLAYERS
            player1.draw(g2);
            player2.draw(g2);

            // UI
            ui.draw(g2);

            //DESENHANDO VIDA (CORAÇÕES)
            if(!ui.gameFinished){
                // 1. Vidas do Player 1 (Canto superior esquerdo, abaixo das chaves)
                int xP1 = tileSize / 2;
                int yP1 = tileSize + 30; // Desenha um pouco mais pra baixo da chave

                for (int i = 0; i < player1.maxLife; i++) {
                    if (i < player1.life) {
                        // Coração Cheio
                        g2.drawImage(heart.image, xP1, yP1, null);
                    } else {
                        // Coração Vazio
                        g2.drawImage(heart.image3, xP1, yP1, null);
                    }
                    xP1 += tileSize + 10; // Pula para o lado pro próximo coração
                }

                // 2. Vidas do Player 2 (Canto superior direito)
                int xP2 = screenWidth - (tileSize * 4); // Puxa pro lado direito
                int yP2 = tileSize + 30;

                for (int i = 0; i < player2.maxLife; i++) {
                    if (i < player2.life) {
                        g2.drawImage(heart.image, xP2, yP2, null);
                    } else {
                        g2.drawImage(heart.image3, xP2, yP2, null);
                    }
                    xP2 += tileSize + 10;
                }
            }

        }

        // DEBUG (Fim) - Fica FORA do else para funcionar em todas as telas!
        if (keyP1.checkDrawTime || keyP2.checkDrawTime) {
            long drawEnd = System.nanoTime();
            long passed = drawEnd - drawStart;

            g2.setColor(Color.white);
            g2.drawString("Draw Time: " + passed, 10, 400);
            System.out.println("Draw Time: " + passed);
        }

        g2.dispose();
    }
    public void playMusic ( int i){
        music.setFile(i);
        music.play();
        music.loop();
    }
    public void stopMusic () {
        music.stop();
    }
    public void playSE ( int i){//playSE = play Sound Effect
        sound.setFile(i);
        sound.play();
    }
}
