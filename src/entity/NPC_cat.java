
package entity;

import main.GamePanel;
import main.UtilityTool;

import java.util.Random;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

public class NPC_cat extends Entity {

    int actionLockCounter = 0;
    public NPC_cat(GamePanel gp) {
        super(gp);

        direction = "right";
        speed = 1;

        getNPCImage();
    }

    public void getNPCImage() {

        right1 = setup("npc1");
        left1 = setup("npc2");

    }

    public BufferedImage setup(String imageName) {

        UtilityTool uTool = new UtilityTool();
        BufferedImage image = null;

        try {
            image = ImageIO.read(
                getClass().getResourceAsStream("/npc/" + imageName + ".png")
            );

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

        int screenX = worldX - gp.cameraX + gp.screenWidth / 2;
        int screenY = worldY - gp.cameraY + gp.screenHeight / 2;

        g2.drawImage(image, screenX, screenY, null);
    }

   
    @Override
    public void setAction() {

        actionLockCounter++;

        if(actionLockCounter == 120) {

            Random random = new Random();
            int i = random.nextInt(100) + 1;

            if(i <= 50) {
                direction = "left";
            }

            if(i > 50) {
                direction = "right";
            }

            actionLockCounter = 0;
        }
    }

}
