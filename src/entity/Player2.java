package entity;

import main.GamePanel;
import main.KeyHandlerP2;
import main.UtilityTool;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.Rectangle;

public class Player2 extends Entity{

    KeyHandlerP2 keyP2;
    public int hasKeyp2 = 0;
    public boolean hasBoneP2 = false;

    public String currentCharacter = "Ladino"; // Padrão do Player 2

    public Player2(GamePanel gp, KeyHandlerP2 keyP2){
        super(gp);
        this.keyP2 = keyP2;

        // --- HITBOX DO PLAYER 2 (Sprite 96x96) ---
        solidArea = new Rectangle();
        solidArea.x =36;
        solidArea.y = 72;
        solidAreaDefaultX =  solidArea.x;
        solidAreaDefaultY =  solidArea.y;
        solidArea.width = 24;
        solidArea.height = 24;

        setDefaultValues();
        getPlayerImage();
    }

    public void setCharacter(String type) {
        this.currentCharacter = type;
        getPlayerImage();
        setDefaultLife();
        if (currentCharacter.equals("Mago")) {
            speed = 6; // Mago é mais rápido, tem pés leves devido a sua magia
        } else {
            speed = 4; // Guerreiro e Ladino
        }
    }

    public void setDefaultLife() {
        if (currentCharacter.equals("Guerreiro")) {
            maxLife = 3;
        } else {
            maxLife = 2; // Ladino e Mago
        }
        life = maxLife;
    }

    public void setDefaultValues(){
        worldX = gp.tileSize * 24;
        worldY = gp.tileSize * 20;
        direction = "down";
        // Definir a velocidade inicial com base no personagem padrão
        if (currentCharacter.equals("Mago")) {
            speed = 6;
        } else {
            speed = 4;
        }
    }

    public void getPlayerImage() {
        String folder = "";
        String prefix = "";

        switch (currentCharacter) {
            case "Guerreiro":
                folder = "/guerreiro/";
                prefix = "Guerreiro";
                break;
            case "Ladino":
                folder = "/ladino/";
                prefix = "Ladino";
                break;
            case "Mago":
                folder = "/mago/";
                prefix = "Mago";
                break;
        }
        up1 = setup(folder + prefix + "Back1");
        up2 = setup(folder + prefix + "Back2");
        up3 = setup(folder + prefix + "Back3");
        up4 = setup(folder + prefix + "Back4");
        up5 = setup(folder + prefix + "Back5");
        up6 = setup(folder + prefix + "Back6");
        up7 = setup(folder + prefix + "Back7");
        up8 = setup(folder + prefix + "Back8");

        down1 = setup(folder + prefix + "Front1");
        down2 = setup(folder + prefix + "Front2");
        down3 = setup(folder + prefix + "Front3");
        down4 = setup(folder + prefix + "Front4");
        down5 = setup(folder + prefix + "Front5");
        down6 = setup(folder + prefix + "Front6");
        down7 = setup(folder + prefix + "Front7");
        down8 = setup(folder + prefix + "Front8");

        right1 = setup(folder + prefix + "Right1");
        right2 = setup(folder + prefix + "Right2");
        right3 = setup(folder + prefix + "Right3");
        right4 = setup(folder + prefix + "Right4");

        left1 = setup(folder + prefix + "Left1");
        left2 = setup(folder + prefix + "Left2");
        left3 = setup(folder + prefix + "Left3");
        left4 = setup(folder + prefix + "Left4");
    }


    public BufferedImage setup(String fullPath){
        UtilityTool uTool = new UtilityTool();
        BufferedImage image = null;

            try {
                image = ImageIO.read(getClass().getResourceAsStream(fullPath + ".png"));
                image = uTool.scaleImage(image, gp.charSize, gp.charSize);
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("Erro ao carregar imagem: " + fullPath);
            }
            return image;
    }

    public void update(){
        if (life <= 0) {
            gp.ui.gameOver = true;
            return; // Impede que ele continue se movendo
        }
        // --- SISTEMA DE ATAQUE ---
        // O ataque tem prioridade e NÃO deixa o personagem andar
        if (keyP2.attackPressed) {
            attacking = true;

            // Define a hitbox do ataque baseada na direção
            switch (direction) {
                case "up": attackArea = new Rectangle(worldX, worldY - 96, 96, 96); break;
                case "down": attackArea = new Rectangle(worldX, worldY + 96, 96, 96); break;
                case "left": attackArea = new Rectangle(worldX - 96, worldY, 96, 96); break;
                case "right": attackArea = new Rectangle(worldX + 96, worldY, 96, 96); break;
            }

            // Checa se o ataque acertou algum monstro
            gp.collisionCheck.checkPlayerMonster(this, gp.monster);

            // TRAVA DE ATAQUE: Impede que ele bata infinitas vezes por segundo
            keyP2.attackPressed = false;

        } else {
            // Se não estiver atacando, ele pode andar normalmente
            attacking = false;

            // Movimento e colisões
            if(keyP2.upPressed == true || keyP2.downPressed == true ||
                    keyP2.leftPressed == true || keyP2.rightPressed == true){

                if(keyP2.upPressed == true) direction = "up";
                else if(keyP2.downPressed == true) direction = "down";
                else if(keyP2.leftPressed == true) direction = "left";
                else if(keyP2.rightPressed == true) direction = "right";

                //CHECK TILE COLLISION
                collisionOn = false;
                gp.collisionCheck.checkTile(this);
                int objIndex = gp.collisionCheck.checkObject(this);
                pickUpObjectP2(objIndex);
                int npcIndex = gp.collisionCheck.checkEntity(this, gp.npc);
                interactNPC(npcIndex);

                //SE COLLISION = FALSE, PLAYER PODE MOVER
                if(collisionOn == false){
                    switch(direction){
                        case "up": worldY -= speed; break;
                        case "down": worldY += speed; break;
                        case "left": worldX -= speed; break;
                        case "right": worldX += speed; break;
                    }
                }

                //sprites left e right
                spriteCounterLR++;
                if(spriteCounterLR > 12){
                    if(spriteNumLR == 1) spriteNumLR = 2;
                    else if(spriteNumLR == 2) spriteNumLR = 3;
                    else if(spriteNumLR == 3) spriteNumLR = 4;
                    else if(spriteNumLR == 4) spriteNumLR = 1;
                    spriteCounterLR = 0;
                }
                //sprites up e down
                spriteCounterUPDOWN++;
                if(spriteCounterUPDOWN > 9){
                    if(spriteNumUPDOWN == 1) spriteNumUPDOWN = 2;
                    else if(spriteNumUPDOWN == 2) spriteNumUPDOWN = 3;
                    else if(spriteNumUPDOWN == 3) spriteNumUPDOWN = 4;
                    else if(spriteNumUPDOWN == 4) spriteNumUPDOWN = 5;
                    else if(spriteNumUPDOWN == 5) spriteNumUPDOWN = 6;
                    else if(spriteNumUPDOWN == 6) spriteNumUPDOWN = 7;
                    else if(spriteNumUPDOWN == 7) spriteNumUPDOWN = 8;
                    else if(spriteNumUPDOWN == 8) spriteNumUPDOWN = 1;
                    spriteCounterUPDOWN = 0;
                }
            }
        }

        // SISTEMA DE INVENCIBILIDADE
        if (invincible) {
            invincibleCounter++;
            if (invincibleCounter > 60) {
                invincible = false;
                invincibleCounter = 0;
            }
        }
    }

    //INTERAÇÃO P2 COM NPC
    public void interactNPC(int i) {
        if(i != 999) {
            if(gp.keyP2.enterPressed == true){
                gp.gameState = gp.dialogueState;
                gp.npc[i].speak();
            }
            gp.keyP2.enterPressed = false;
        }
    }

    public void draw(Graphics2D g2){
        BufferedImage image = null;

        switch(direction){
            case "up":
                if(spriteNumUPDOWN == 1){
                    image = up1;
                }
                if(spriteNumUPDOWN == 2){
                    image = up2;
                }
                if(spriteNumUPDOWN == 3){
                    image = up3;
                }
                if(spriteNumUPDOWN == 4){
                    image = up4;
                }
                if(spriteNumUPDOWN == 5){
                    image = up5;
                }
                if(spriteNumUPDOWN == 6){
                    image = up6;
                }
                if(spriteNumUPDOWN == 7){
                    image = up7;
                }
                if(spriteNumUPDOWN == 8){
                    image = up8;
                }
                break;
            case "down":
                if(spriteNumUPDOWN == 1){
                    image = down1;
                }
                if(spriteNumUPDOWN == 2){
                    image = down2;
                }
                if(spriteNumUPDOWN == 3){
                    image = down3;
                }
                if(spriteNumUPDOWN == 4){
                    image = down4;
                }
                if(spriteNumUPDOWN == 5){
                    image = down5;
                }
                if(spriteNumUPDOWN == 6){
                    image = down6;
                }
                if(spriteNumUPDOWN == 7){
                    image = down7;
                }
                if(spriteNumUPDOWN == 8){
                    image = down8;
                }
                break;
            case "left":
                if(spriteNumLR == 1){
                    image = left1;
                }
                if(spriteNumLR == 2){
                    image = left2;
                }
                if(spriteNumLR == 3){
                    image = left3;
                }
                if(spriteNumLR == 4){
                    image = left4;
                }
                break;
            case "right":
                if(spriteNumLR == 1){
                    image = right1;
                }
                if(spriteNumLR == 2){
                    image = right2;
                }
                if(spriteNumLR == 3){
                    image = right3;
                }
                if(spriteNumLR == 4){
                    image = right4;
                }
                break;
        }
        int screenX = worldX - gp.cameraX + gp.screenWidth / 2;
        int screenY = worldY - gp.cameraY + gp.screenHeight / 2;

        g2.drawImage(image, screenX, screenY, null);
    }

    public void pickUpObjectP2(int i) {

        if(i != 999) {

            String objectName = gp.obj[i].name;

            switch(objectName) {

                case "Key":
                    gp.playSE(1);
                    hasKeyp2++;
                    gp.obj[i] = null;
                    gp.ui.showMessage("Player 2 pegou uma chave!");
                    break;

                case "Door":
                    // Condição nova para o Ladino
                    if(hasKeyp2 > 0 || currentCharacter.equals("Ladino")){
                        gp.playSE(3);
                        gp.obj[i] = null;

                        // Só gasta a chave se o jogador NÃO for o Ladino e tiver chave
                        if (hasKeyp2 > 0 && !currentCharacter.equals("Ladino")) {
                            hasKeyp2--;
                        }

                        gp.ui.showMessage("Porta destrancada!");
                    }else{
                        gp.ui.showMessage("Porta trancada, precisa de chave!");
                    }
                    break;

                case "OssoSagrado":
                    hasBoneP2 = true;
                    gp.ui.gameFinished = true;
                    gp.stopMusic();
                    gp.playSE(4);
                    break;

            }

        }
    }
}
