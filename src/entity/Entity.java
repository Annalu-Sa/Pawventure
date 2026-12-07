package entity;

import java.awt.image.BufferedImage;
import java.awt.Rectangle;
import main.GamePanel;
import java.awt.Graphics2D;

//CLASSE MÃE DE PLAYER, MONSTRO E NPC CLASS
public class Entity {

    public GamePanel gp;

    public int worldX, worldY; //posição do personagem no mapa mundo
    public int speed;


    public int spriteCounterUPDOWN = 0;
    public int spriteNumUPDOWN = 1;

    public int spriteCounterLR = 0;
    public int spriteNumLR = 1;

    //BufferedImage usamos pra guardar e usar nossas imgs
    public BufferedImage right1, right2, right3, right4,
                         left1, left2, left3, left4,
                         down1, down2, down3, down4, down5, down6, down7, down8,/*down = front*/
                         up1, up2, up3, up4, up5, up6, up7, up8; //back
    public String direction;

    public Rectangle solidArea = new Rectangle(0, 0, 48, 48); //área de colisão do personagem default solid area

    public int solidAreaDefaultX = solidArea.x, solidAreaDefaultY = solidArea.y;

    public boolean collisionOn = false;

    public Rectangle attackArea = new Rectangle(0, 0, 0, 0);
    public boolean attacking = false;
    public boolean alive = true;
    public boolean dying = false;
    public int dyingCounter = 0;

    public boolean invincible = false;
    public int invincibleCounter = 0;

    public int actionLockCounter = 0;

    String dialogues[] = new String[20];
    int dialogueIndex = 0;

    //VIDA DO PERSONAGEM!
    public int maxLife;
    public int life;

    public Entity(GamePanel gp) {
        this.gp = gp;
    }

    public void speak() {}

    public void setAction() {}

    public void update() {
        setAction(); //o metodo setAction da entity está vazio, mas de NPC class está preenchido
        //o mesmo metodo tem preferencia para a subclasse

        collisionOn = false;
        gp.collisionCheck.checkTile(this);

        if (collisionOn == false) {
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
        spriteCounterLR++;
            if(spriteCounterLR > 12){
                if(spriteNumLR == 1){
                    spriteNumLR = 2;
                }
                else if(spriteNumLR == 2){
                    spriteNumLR = 3;
                }
                else if(spriteNumLR == 3){
                    spriteNumLR = 4;
                }
                else if(spriteNumLR == 4){
                    spriteNumLR = 1;
                }
                spriteCounterLR = 0;
            }
    }
    public void draw(Graphics2D g2) {

    }

}
