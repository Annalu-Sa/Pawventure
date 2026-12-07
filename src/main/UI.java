package main;

import entity.Player1;
import entity.Player2;
import object.OBJ_Key;
import object.OBJ_OssoSagrado;

import java.awt.Graphics2D;
import java.awt.Font;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.text.DecimalFormat;
import javax.imageio.ImageIO; // Import necessário para a imagem
import java.io.IOException; // Import necessário para o try-catch

//User Interface: lida com a interface de usuário
public class UI {

    GamePanel gp;
    Graphics2D g2;

    Font ataria_30;
    BufferedImage keyImage;
    BufferedImage imagemFinal; // <-- NOVA IMAGEM DE FUNDO FINAL

    public boolean messageOn = false;
    public String message = "";
    int messageCounter = 0;
    public boolean gameFinished = false;
    public String currentDialogue = "";
    public BufferedImage imagemGameOver;
    public boolean gameOver = false;
    double playTime = 0;
    DecimalFormat dFormat = new DecimalFormat("#0.00");

    public UI(GamePanel gp){
        this.gp = gp;

        ataria_30 = new Font("Ataria", Font.BOLD, 30);

        OBJ_Key key = new OBJ_Key(gp);
        keyImage = key.image;

        // --- CARREGANDO A IMAGEM DE FINAL DE JOGO ---
        try {
            imagemFinal = ImageIO.read(getClass().getResourceAsStream("/menu/final_homenagem.jpg"));
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Erro ao carregar a imagem de final de jogo!");
        }
        // --- GAME OVER ---
        try {
            imagemGameOver = ImageIO.read(getClass().getResourceAsStream("/menu/game_over.png"));
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Erro ao carregar a imagem de Game Over!");
        }
    }

    public void showMessage(String text){
        message = text;
        messageOn = true;
    }

    public void draw(Graphics2D g2){

        this.g2 = g2;

        g2.setFont(ataria_30);
        g2.setColor(Color.white);

        // GAME OVER
        if(gameOver == true){
            // Desenha a imagem de fundo ocupando a tela toda
            if (imagemGameOver != null) {
                g2.drawImage(imagemGameOver, 0, 0, gp.screenWidth, gp.screenHeight, null);
            } else {
                g2.setColor(Color.black);
                g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
            }

            // Texto informando como voltar ao menu
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 25F));
            g2.setColor(Color.WHITE); // Ou uma cor que contraste bem com a sua imagem
            String texto = "Pressione ENTER ou 1 para voltar ao menu";
            int x = getXforCenteredText(texto);
            g2.drawString(texto, x, gp.screenHeight - 50);

            return; // Para o desenho aqui, não desenha o resto do jogo por baixo
        }
        // GAME FINISHED
        if(gameFinished == true){

            // Desenha a imagem de fundo ocupando a tela toda
            if (imagemFinal != null) {
                g2.drawImage(imagemFinal, 0, 0, gp.screenWidth, gp.screenHeight, null);
            } else {
                // Se der erro na imagem, fundo preto para não quebrar o jogo
                g2.setColor(Color.black);
                g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
            }

            // CONFIGURAÇÃO DOS TEXTOS NA PARTE SUPERIOR
            // Para dar leitura sobre a foto clara, texto marrom escuro com sombra
            int x = gp.screenWidth/2;
            // --- TEXTOS DO FINAL ---
            int y = 120;

            // 1. TÍTULO: "Parabéns!"
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 50F));
            String titulo = "Parabéns!";

            // Sombra
            g2.setColor(Color.WHITE);
            g2.drawString(titulo, getXforCenteredText(titulo) + 2, y + 2);
            // Texto Principal
            g2.setColor(new Color(80, 40, 20)); // Marrom escuro
            g2.drawString(titulo, getXforCenteredText(titulo), y);

            // 2. SUBTÍTULO: "Você achou o Osso Sagrado!"
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 30F));
            String sub1 = "Você achou o Osso Sagrado!";

            // Sombra
            g2.setColor(Color.WHITE);
            g2.drawString(sub1, getXforCenteredText(sub1) + 2, y + 52);
            // Texto Principal
            g2.setColor(new Color(80, 40, 20));
            g2.drawString(sub1, getXforCenteredText(sub1), y + 50);

            // 3. AGRADECIMENTO: "Obrigada por jogar!"
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 30F));
            String sub2 = "Obrigada por jogar!";

            // Sombra
            g2.setColor(Color.WHITE);
            g2.drawString(sub2, getXforCenteredText(sub2) + 2, y + 92);
            // Texto Principal
            g2.setColor(new Color(80, 40, 20));
            g2.drawString(sub2, getXforCenteredText(sub2), y + 90);

            // 4. TEMPO DE JOGO
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 25F));
            String text3 = "Seu tempo de jogo é: " + dFormat.format(playTime);

            // Sombra
            g2.setColor(Color.WHITE);
            g2.drawString(text3, getXforCenteredText(text3) + 2, y + 132);
            // Texto Principal
            g2.setColor(new Color(80, 40, 20));
            g2.drawString(text3, getXforCenteredText(text3), y + 130);

        }

        // PAUSE STATE
        else if(gp.gameState == gp.pauseState){
            drawPauseScreen();
        }

        // DIALOGUE STATE
        else if(gp.gameState == gp.dialogueState){
            drawDialogueScreen();
        }

        // PLAY STATE
        else if(gp.gameState == gp.playState){

            // --- CHAVES DO PLAYER 1 ---
            g2.drawImage(keyImage, 20, 20, 48, 48, null);
            g2.drawString("P1: " + gp.player1.hasKeyp1, 60, 50);

            // --- CHAVES DO PLAYER 2 ---
            // Jogando a chave do P2 mais para a direita (x=580)
            g2.drawImage(keyImage, 580, 20, 48, 48, null);
            g2.drawString("P2: " + gp.player2.hasKeyp2, 620, 50);

            // --- TEMPO DE JOGO ---
            playTime += (double)1/60;
            g2.drawString("Tempo: " + dFormat.format(playTime),
                    gp.tileSize*5, gp.tileSize);

            // --- MESSAGE ---
            if(messageOn == true){
                g2.setFont(g2.getFont().deriveFont(15F));
                g2.drawString(message, 260, 500);

                messageCounter++;

                if(messageCounter > 120){
                    messageCounter = 0;
                    messageOn = false;
                }
            }
        }
    }

    public void drawPauseScreen(){
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 80F));
        String text = "PAUSED";
        int x = getXforCenteredText(text);

        int y = gp.screenHeight/2;

        g2.drawString(text, x, y);
    }

    public void drawDialogueScreen(){
        // WINDOW
        int x = gp.tileSize*2;
        int y = gp.tileSize/2;
        int width = gp.screenWidth - (gp.tileSize*4);
        int height = gp.tileSize*4;
        drawSubWindow(x, y, width, height);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 32F));
        x += gp.tileSize;
        y += gp.tileSize;
        for(String line: currentDialogue.split("\n")){
            g2.drawString(line, x, y);
            y += 40;
        }
    }
    public void drawSubWindow(int x, int y, int width, int height){

        Color c = new Color(0, 0, 0, 200); //200 ajusta opacidade da janela de dialogo
        g2.setColor(c);
        g2.fillRoundRect(x, y, width, height, 35, 35); //dimensoes do retangulo onde aparece o dialogo ao encostar no npc

        //borda branca do retangulo
        c = new Color(255, 255, 255);
        g2.setColor(c);
        g2.setStroke(new java.awt.BasicStroke(5));
        g2.drawRoundRect(x+5, y+5, width-10, height-10, 25, 25);

    }
    public int getXforCenteredText(String text){
        int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int x = gp.screenWidth/2 - length/2;
        return x;
    }
}