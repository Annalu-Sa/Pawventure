package entity;

import main.GamePanel;
import main.KeyHandlerP1;
import main.UtilityTool;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.Rectangle;

public class Player1 extends Entity{

    KeyHandlerP1 keyP1;
    public int hasKeyp1 = 0;
    public boolean hasBoneP1 = false;

    // Variável que guarda qual personagem está ativo
    public String currentCharacter = "Guerreiro";

    public Player1(GamePanel gp, KeyHandlerP1 keyP1){
        super(gp);  //chamando o construtor da superclasse Entity
        this.keyP1 = keyP1;

        // --- HITBOX DO PLAYER 1 (Sprite 96x96) ---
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

    // Método chamado pelo GamePanel quando o jogador confirma no menu
    public void setCharacter(String type) {
        this.currentCharacter = type;
        getPlayerImage(); // Recarrega as imagens do personagem escolhido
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

    public void setDefaultValues(){//set p1 default position
        worldX = gp.tileSize * 22;
        worldY = gp.tileSize * 20;
        direction = "down";
        // Definir a velocidade inicial com base no personagem padrão
        if (currentCharacter.equals("Mago")) {
            speed = 6;
        } else {
            speed = 4;
        }
    }

    public void getPlayerImage(){
        // Define a pasta baseada na escolha do jogador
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
                folder = "/mago/"; // Crie essa pasta com as imagens do mago
                prefix = "Mago";
                break;
        }
        // Carrega as imagens concatenando a pasta + o nome do arquivo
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

        try{
            image = ImageIO.read(getClass().getResourceAsStream(fullPath + ".png"));
            image = uTool.scaleImage(image, gp.charSize, gp.charSize);

        }catch(IOException e){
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
            if (keyP1.attackPressed) {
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
                keyP1.attackPressed = false;

            } else {
                // Se não estiver atacando, ele pode andar normalmente
                attacking = false;

                // Movimento e colisões
                if(keyP1.upPressed == true || keyP1.downPressed == true ||
                        keyP1.leftPressed == true || keyP1.rightPressed == true){

                    if(keyP1.upPressed == true) direction = "up";
                    else if(keyP1.downPressed == true) direction = "down";
                    else if(keyP1.leftPressed == true) direction = "left";
                    else if(keyP1.rightPressed == true) direction = "right";

                    //CHECK TILE COLLISION
                    collisionOn = false;
                    gp.collisionCheck.checkTile(this);
                    int objIndex = gp.collisionCheck.checkObject(this);
                    pickUpObjectP1(objIndex);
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
//        //PLAYER 1 MOVIMENTACAO:
//        if(keyP1.upPressed == true || keyP1.downPressed == true ||
//                keyP1.leftPressed == true|| keyP1.rightPressed == true || keyP1.attackPressed == true){
//            if(keyP1.upPressed == true){
//                direction = "up";
//            }
//            else if(keyP1.downPressed == true){
//                direction = "down";
//            }
//            else if(keyP1.leftPressed == true){
//                direction = "left";
//            }
//            else if(keyP1.rightPressed == true){
//                direction = "right";
//            }
//
//            // --- SISTEMA DE ATAQUE ---
//            if (keyP1.attackPressed) {
//                attacking = true;
//                // Define a hitbox do ataque baseada na direção
//                switch (direction) {
//                    case "up": attackArea = new Rectangle(worldX, worldY - 96, 96, 96); break;
//                    case "down": attackArea = new Rectangle(worldX, worldY + 96, 96, 96); break;
//                    case "left": attackArea = new Rectangle(worldX - 96, worldY, 96, 96); break;
//                    case "right": attackArea = new Rectangle(worldX + 96, worldY, 96, 96); break;
//                }
//
//                // Checa se o ataque acertou algum monstro
//                gp.collisionCheck.checkPlayerMonster(this, gp.monster);
//            } else {
//                attacking = false;
//            }
//
//            //CHECK TILE COLLISION
//            collisionOn = false;
//            gp.collisionCheck.checkTile(this);
//
//            //CHECK OBJECT COLLISION
//            int objIndex = gp.collisionCheck.checkObject(this);
//
//            pickUpObjectP1(objIndex);
//
//            //CHECK NPC COLLISION
//            int npcIndex = gp.collisionCheck.checkEntity(this, gp.npc);
//            interactNPC(npcIndex);
//
//            //SE COLLISION = FALSE, PLAYER PODE MOVER
//            if(collisionOn == false){
//                switch(direction){
//                    case "up":
//                        worldY -= speed;
//                        break;
//                    case "down":
//                        worldY += speed;
//                        break;
//                    case "left":
//                        worldX -= speed;
//                        break;
//                    case "right":
//                        worldX += speed;
//                        break;
//                }
//            }
//            // SISTEMA DE INVENCIBILIDADE
//            if (invincible) {
//                invincibleCounter++;
//                if (invincibleCounter > 60) { // 60 frames = 1 segundo de invencibilidade
//                    invincible = false;
//                    invincibleCounter = 0;
//                }
//            }
//
//            //sprites left e right
//            spriteCounterLR++;
//            if(spriteCounterLR > 12){
//                if(spriteNumLR == 1){
//                    spriteNumLR = 2;
//                }
//                else if(spriteNumLR == 2){
//                    spriteNumLR = 3;
//                }
//                else if(spriteNumLR == 3){
//                    spriteNumLR = 4;
//                }
//                else if(spriteNumLR == 4){
//                    spriteNumLR = 1;
//                }
//                spriteCounterLR = 0;
//            }
//            //sprites up e down
//            spriteCounterUPDOWN++;
//            if(spriteCounterUPDOWN > 9){
//                if(spriteNumUPDOWN == 1){
//                    spriteNumUPDOWN = 2;
//                }
//                else if(spriteNumUPDOWN == 2){
//                    spriteNumUPDOWN = 3;
//                }
//                else if(spriteNumUPDOWN == 3){
//                    spriteNumUPDOWN = 4;
//                }
//                else if(spriteNumUPDOWN == 4){
//                    spriteNumUPDOWN = 5;
//                }
//                else if(spriteNumUPDOWN == 5){
//                    spriteNumUPDOWN = 6;
//                }
//                else if(spriteNumUPDOWN == 6){
//                    spriteNumUPDOWN = 7;
//                }
//                else if(spriteNumUPDOWN == 7){
//                    spriteNumUPDOWN = 8;
//                }
//                else if(spriteNumUPDOWN == 8){
//                    spriteNumUPDOWN = 1;
//                }
//                spriteCounterUPDOWN = 0;
//            }
//        }
//    }

    //INTERAÇÃO P1 COM NPC
    public void interactNPC(int i) {
        if(i != 999) {
            if(gp.keyP1.onePressed == true) {
                gp.gameState = gp.dialogueState;
                gp.npc[i].speak();
            } 
        }
        gp.keyP1.onePressed = false;
    }

    public void draw(Graphics2D g2){
        BufferedImage image = null;

        //BASEADO NA DIREÇÃO, AS IMAGENS SÃO ESCOLHIDAS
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

    public void pickUpObjectP1(int i) {

        if(i != 999) {
             String objectName = gp.obj[i].name;

            switch(objectName) {

                case "Key":
                    gp.playSE(1);
                    hasKeyp1++;
                    gp.obj[i] = null;
                    gp.ui.showMessage("Player 1 pegou uma chave!");
                    break;

                case "Door":
                    if(hasKeyp1 > 0  || currentCharacter.equals("Ladino")){
                        gp.playSE(3);
                        gp.obj[i] = null;

                        //só gasta chave se NÃO for ladino
                        if (hasKeyp1 > 0 && !currentCharacter.equals("Ladino")) {
                            hasKeyp1--;
                        }
                        gp.ui.showMessage("Porta destrancada!");
                    }else{
                        gp.ui.showMessage("Porta trancada, precisa de chave!");
                    }
                    break;

                case "OssoSagrado":
                    hasBoneP1 = true;
                    gp.ui.gameFinished = true;
                    gp.stopMusic();
                    gp.playSE(4);
                    break;
            }
            
        }
    }
}
