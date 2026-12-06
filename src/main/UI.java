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

//User Interface: lida com a interface de usuário
public class UI {

    GamePanel gp;
    Graphics2D g2;

    Font ataria_30;
    BufferedImage keyImage;
    BufferedImage ossoSagrado;
    public boolean messageOn = false;
    public String message = "";
    int messageCounter = 0;
    public boolean gameFinished = false;
    public String currentDialogue = "";

    double playTime = 0;
    DecimalFormat dFormat = new DecimalFormat("#0.00");

    public UI(GamePanel gp){
        this.gp = gp;

        ataria_30 = new Font("Ataria", Font.BOLD, 30);
        OBJ_Key key = new OBJ_Key(gp);
        keyImage = key.image;

        OBJ_OssoSagrado osso = new OBJ_OssoSagrado(gp);
        ossoSagrado = osso.image;
    }

    public void showMessage(String text){
        message = text;
        messageOn = true;
    }
    

public void draw(Graphics2D g2){

    this.g2 = g2;

    g2.setFont(ataria_30);
    g2.setColor(Color.white);

    // GAME FINISHED
    if(gameFinished == true){

        g2.setFont(ataria_30);
        g2.setColor(Color.yellow);

        int x = gp.screenWidth/2;
        int y = gp.screenHeight/2;

        g2.drawImage(ossoSagrado, gp.tileSize*5, gp.tileSize*5, x, y, null);

        g2.setFont(g2.getFont().deriveFont(40F));
        g2.drawString("Parabéns!", 200, 460);

        g2.setFont(g2.getFont().deriveFont(30F));
        g2.drawString("Você achou o Osso Sagrado!", 160, 500);

        g2.setFont(g2.getFont().deriveFont(20F));
        g2.drawString("Seu tempo de jogo é: " + dFormat.format(playTime), 180, 540);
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

        // CHAVES
        g2.drawImage(keyImage, gp.tileSize/2, gp.tileSize/4,
                gp.tileSize+10, gp.tileSize+10, null);

        g2.drawString("P1: " + gp.player1.hasKeyp1, 72, 50);

        g2.drawImage(keyImage, 600, 8,
                gp.tileSize+10, gp.tileSize+10, null);

        g2.drawString("P2: " + gp.player2.hasKeyp2, 650, 50);

        // TEMPO DE JOGO
        playTime += (double)1/60;

        g2.drawString("Tempo: " + dFormat.format(playTime),
                gp.tileSize*5, gp.tileSize);

        // MESSAGE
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
