package entity;

import main.GamePanel;
import main.UtilityTool;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;

public class Monster extends Entity {

    public Monster(GamePanel gp) {
        super(gp);

        direction = "down";
        speed = 1;
        maxLife = 2; // quantas batidas o monstro aguenta
        life = maxLife;

        // --- HITBOX DO MONSTRO (Sprite 96x96) ---
        solidArea = new Rectangle();
        solidArea.x = 24;
        solidArea.y = 72;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        solidArea.width = 32;
        solidArea.height = 32;

        getMonsterImage();
    }

    public void getMonsterImage() {
        // Carregando as imagens com base nos seus arquivos
        up1 = setup("/monstro/monstroBack1");
        up2 = setup("/monstro/monstroBack2");
        down1 = setup("/monstro/monstroFront1");
        down2 = setup("/monstro/monstroFront2");
        left1 = setup("/monstro/monstroLeft1");
        left2 = setup("/monstro/monstroLeft2");
        right1 = setup("/monstro/monstroRight1");
        right2 = setup("/monstro/monstroRight2");
    }

    public BufferedImage setup(String imageName) {
        UtilityTool uTool = new UtilityTool();
        BufferedImage image = null;
        try {
            image = ImageIO.read(getClass().getResourceAsStream(imageName + ".png"));
            image = uTool.scaleImage(image, gp.charSize, gp.charSize);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return image;
    }

    @Override
    public void setAction() {
        actionLockCounter++;
        if (actionLockCounter == 120) {
            Random random = new Random();
            int i = random.nextInt(100) + 1;

            if (i <= 25) direction = "up";
            if (i > 25 && i <= 50) direction = "down";
            if (i > 50 && i <= 75) direction = "left";
            if (i > 75 && i <= 100) direction = "right";

            actionLockCounter = 0;
        }
    }

    @Override
    public void update() {
        // --- SISTEMA DE MORTE DO MONSTRO ---
        if (dying) {
            dyingCounter++;
            if (dyingCounter > 60) {
                alive = false; // Monstro morreu de vez
            }
        } else {
            // --- SE ESTIVER VIVO, ELE SE MOVIMENTA ---
            setAction();

            collisionOn = false;
            gp.collisionCheck.checkTile(this);
            gp.collisionCheck.checkPlayer(this);

            // Se não colidiu, ele anda
            if (!collisionOn) {
                switch (direction) {
                    case "up": worldY -= speed; break;
                    case "down": worldY += speed; break;
                    case "left": worldX -= speed; break;
                    case "right": worldX += speed; break;
                }
            }

            // Animação básica (2 frames)
            spriteCounterLR++;
            if (spriteCounterLR > 12) {
                if (spriteNumLR == 1) {
                    spriteNumLR = 2;
                } else if (spriteNumLR == 2) {
                    spriteNumLR = 1;
                }
                spriteCounterLR = 0;
            }
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        // Se o monstro não estiver vivo, não desenha nada
        if (!alive) return;

        BufferedImage image = null;

        switch (direction) {
            case "up":
                if (spriteNumLR == 1) image = up1;
                if (spriteNumLR == 2) image = up2;
                break;
            case "down":
                if (spriteNumLR == 1) image = down1;
                if (spriteNumLR == 2) image = down2;
                break;
            case "left":
                if (spriteNumLR == 1) image = left1;
                if (spriteNumLR == 2) image = left2;
                break;
            case "right":
                if (spriteNumLR == 1) image = right1;
                if (spriteNumLR == 2) image = right2;
                break;
        }

        int screenX = worldX - gp.cameraX + gp.screenWidth / 2;
        int screenY = worldY - gp.cameraY + gp.screenHeight / 2;

        // Se estiver morrendo, deixa ele transparente (piscando)
        if (dying) {
            g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, (float) (dyingCounter % 10) / 10));
        }

        g2.drawImage(image, screenX, screenY, null);

        // Reseta a transparência
        g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 1F));
    }
}