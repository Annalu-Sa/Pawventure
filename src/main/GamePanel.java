package main;

import entity.Entity;
import entity.Player1;
import entity.Player2;
import tile.TileManager;
import object.SuperObject;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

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
    //GAME STATE
    public int gameState;
    public final int playState = 1;
    public final int pauseState = 2;
    public final int dialogueState = 3;

    //CONSTRUTOR DO GamePanel
    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));//define o tamanho dessa classe JPanel
        this.setBackground(Color.black);//cor de fundo da tela default
        this.setDoubleBuffered(true);//se true, todo o desenho deste componente vai ficar offscreen painting buffer meaning
        //offscreen painting buffer meaning: onde uma imagem é desenhada nos bastidores antes de ser exibida na tela principal
        this.addKeyListener(keyP1);
        this.addKeyListener(keyP2);
        this.setFocusable(true);//com isso, GamePanel "foca" em receber tecla (key input)
    }
    
    public void setupGame (){
        aSetter.setObject();
        aSetter.setNPC();
        playMusic(0);
        gameState = playState;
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

    //1. metodo UPDATE INFORMATION, como posicao de personagem
    public void update(){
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

    //2. metodo DRAW THE SCREEN WITH THE UPDATED INFORMATION
    public void paintComponent(Graphics g){//esse metodo "paintComponent" é a forma default de desenhar no JPanel
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g;//tem mais funcoes que Graphics

        // DEBUG
        long drawStart = 0;

        if(keyP1.checkDrawTime || keyP2.checkDrawTime){
            drawStart = System.nanoTime();
        }
        

        //É necessário desenhar o "chão"(tile) antes do player = é como se fosse um layer
        //Se for o contrário o tiles vão cobrir o player character
        tileM.draw(g2);

        //OBJECT
        for(int i = 0; i < obj.length; i++){
            if(obj[i] != null){
                obj[i].draw(g2, this);
            }
        }

        //NPC
        for(int i = 0; i < npc.length; i++){
            if(npc[i] != null){
                npc[i].draw(g2);
            }
        }

        //PLAYERS
        player1.draw(g2);
        player2.draw(g2);

        //UI
        ui.draw(g2);

        // DEBUG
        if(keyP1.checkDrawTime || keyP2.checkDrawTime){

            long drawEnd = System.nanoTime();
            long passed = drawEnd - drawStart;

            g2.setColor(Color.white);
            g2.drawString("Draw Time: " + passed, 10, 400);

            System.out.println("Draw Time: " + passed);
        }
        
        g2.dispose();
    }
    public void playMusic(int i){
        music.setFile(i);
        music.play();
        music.loop();
    }
    public void stopMusic(){
        music.stop();
    }
    public void playSE(int i){//playSE = play Sound Effect
        sound.setFile(i);
        sound.play();
    }
}
