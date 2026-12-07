
package entity;

import main.GamePanel;
import main.UtilityTool;

import java.awt.*;
import java.util.Random;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

public class NPC_cat extends Entity {

    public NPC_cat(GamePanel gp) {
        super(gp);

        direction = "right";
        speed = 1;

        // --- HITBOX DO GATO (Sprite 96x96) ---
        solidArea = new Rectangle();
        solidArea.x = 24;
        solidArea.y = 72;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        solidArea.width = 32;
        solidArea.height = 32;


        getNPCImage();
        setDialogues();
    }

    public void getNPCImage() {

        right1 = setup("npcCatRight");
        left1 = setup("npcCatLeft");

    }

    public BufferedImage setup(String imageName) {

        UtilityTool uTool = new UtilityTool();
        BufferedImage image = null;

        try {
            image = ImageIO.read(
                getClass().getResourceAsStream("/npc/" + imageName + ".png"));

            image = uTool.scaleImage(image, gp.charSize, gp.charSize);

        } catch (IOException e) {
            e.printStackTrace();
        }

        return image;
    }

    @Override
    public void draw(Graphics2D g2) {

        BufferedImage image = null;

        if (direction.equals("right")) {
            image = right1;
        }
        else if (direction.equals("left")) {
            image = left1;
        }
        else if (direction.equals("up")) {
            image = right1;
        }
        else if (direction.equals("down")) {
            image = left1;
        }

        int screenX = worldX - gp.cameraX + gp.screenWidth / 2;
        int screenY = worldY - gp.cameraY + gp.screenHeight / 2;

        g2.drawImage(image, screenX, screenY, null);
    }

    public void setDialogues() {
        dialogues[0] = "Miau Miau! \nOlá aventureiro!";
        dialogues[1] = "Você precisa de ajuda? \nEu posso te ajudar!";
        dialogues[2] = "Você precisa de uma chave \npara abrir a porta! \nLadino não precisa de chave!";
        dialogues[3] = "Derrote os adversários que ficarem no seu caminho! \nVá atrás do Osso Sagrado, Miau!";
        dialogues[4] = "Cuidado! Enconstar no monstro faz você perder vida! Miauuu";
        
    }
   
    @Override
    public void setAction() { //só escolhe a direção

        actionLockCounter++;

        if(actionLockCounter == 120) {

            Random random = new Random();

            // Sorteia um número de 1 a 100 e divide em 4 blocos iguais (25% de chance para cada direção)
            int i = random.nextInt(100) + 1;

            if(i <= 25) direction = "up";
            if(i > 25 && i <= 50) direction = "down";
            if(i > 50 && i <= 75) direction = "left";
            if(i > 75 && i <= 100) direction = "right";

            actionLockCounter = 0;
        }
    }
    @Override
    public void update() {
        setAction();//escolhe a direção

        collisionOn = false;
        gp.collisionCheck.checkTile(this);
        //gp.collisionCheck.checkPlayerNPC(this);

        if (!collisionOn) {
            switch (direction) {
                case "up":
                    worldY -= speed;
                    break;
                case "down":
                    worldY += speed;
                    break;
                case "left":
                    worldX -= speed;
                    break;
                case "right":
                    worldX += speed;
                    break;
            }
        }
    }

    public void speak() {

        if(dialogues[dialogueIndex] == null){
            dialogueIndex = 0;
        }
        gp.ui.currentDialogue = dialogues[dialogueIndex];
        dialogueIndex++;

        switch(gp.player1.direction) { //npc olha só na direção do player 1
            case "up":
                direction = "down";
                break;
            case "down":
                direction = "up";
                break;
            case "left":
                direction = "right";
                break;
            case "right":
                direction = "left";
                break;
        }   
    }
}