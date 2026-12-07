package main;

import entity.Entity;
import entity.Player1;
import entity.Player2;
import object.SuperObject;

import java.awt.*;

public class CollisionChecker {

    GamePanel gp;

    public CollisionChecker(GamePanel gp){
        this.gp = gp;
    }

    public void checkTile(Entity entity) {

        int entityLeftWorldX = entity.worldX + entity.solidArea.x;
        int entityRightWorldX = entity.worldX + entity.solidArea.x + entity.solidArea.width;
        int entityTopWorldY = entity.worldY + entity.solidArea.y;
        int entityBottomWorldY = entity.worldY + entity.solidArea.y + entity.solidArea.height;

        int entityLeftCol = entityLeftWorldX/gp.tileSize;
        int entityRightCol = entityRightWorldX/gp.tileSize;
        int entityTopRow = entityTopWorldY/gp.tileSize;
        int entityBottomRow = entityBottomWorldY/gp.tileSize;

        int tileNum1, tileNum2;

        switch(entity.direction){
            case "up":
                entityTopRow = (entityTopWorldY - entity.speed)/gp.tileSize;
                tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityTopRow];
                tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityTopRow];
                if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                    entity.collisionOn = true;
                }
                break;
            case "down":
                entityBottomRow = (entityBottomWorldY + entity.speed)/gp.tileSize;
                tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityBottomRow];
                tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityBottomRow];
                if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                    entity.collisionOn = true;
                }
                break;
            case "left":
                entityLeftCol = (entityLeftWorldX - entity.speed)/gp.tileSize;
                tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityTopRow];
                tileNum2 = gp.tileM.mapTileNum[entityLeftCol][entityBottomRow];
                if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true) {
                    entity.collisionOn = true;
                }
                break;
            case "right":
                entityRightCol = (entityRightWorldX + entity.speed)/gp.tileSize;
                tileNum1 = gp.tileM.mapTileNum[entityRightCol][entityTopRow];
                tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityBottomRow];
                if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                    entity.collisionOn = true;
                }
                break;
        }
    }

    public int checkObject (Entity entity){

        int index = 999;

        for(int i = 0; i < gp.obj.length; i++){
            if(gp.obj[i] != null){

                //Get entity's solid area position
                entity.solidArea.x = entity.worldX + entity.solidArea.x;
                entity.solidArea.y = entity.worldY + entity.solidArea.y;

                //Get the objects's solid area position
                gp.obj[i].solidArea.x = gp.obj[i].worldX + gp.obj[i].solidArea.x;
                gp.obj[i].solidArea.y = gp.obj[i].worldY + gp.obj[i].solidArea.y;

                switch(entity.direction){
                    case "up":
                        entity.solidArea.y -= entity.speed;
                        if(entity.solidArea.intersects(gp.obj[i].solidArea)){
                            if(gp.obj[i].collision == true){
                                entity.collisionOn = true;
                            }
                            index = i;
                        }
                        break;

                    case "down":
                        entity.solidArea.y += entity.speed;
                        if(entity.solidArea.intersects(gp.obj[i].solidArea)){
                            if(gp.obj[i].collision == true){
                                entity.collisionOn = true;
                            }
                            index = i;
                        }
                        break;

                    case "left":
                        entity.solidArea.x -= entity.speed;
                        if(entity.solidArea.intersects(gp.obj[i].solidArea)){
                            if(gp.obj[i].collision == true){
                                entity.collisionOn = true;
                            }
                            index = i;
                        }
                        break;

                    case "right":
                        entity.solidArea.x += entity.speed;
                        if(entity.solidArea.intersects(gp.obj[i].solidArea)){
                            if(gp.obj[i].collision == true){
                                entity.collisionOn = true;
                            }
                            index = i;
                        }
                        break;
                }
                entity.solidArea.x = entity.solidAreaDefaultX;
                entity.solidArea.y = entity.solidAreaDefaultY;
                gp.obj[i].solidArea.x = gp.obj[i].solidAreaDefaultX;
                gp.obj[i].solidArea.y = gp.obj[i].solidAreaDefaultY;
            }

        }

        return index;
    }

    //SISTEMA DE COLISÃO DE NPC ou DE MONSTRO
    public int checkEntity(Entity entity, Entity[] target){
        int index = 999;  //Se a colisão n acontecer retorna 999

        for(int i = 0; i < target.length; i++){
            if(target[i] != null){

                //Get entity's solid area position
                entity.solidArea.x = entity.worldX + entity.solidArea.x;
                entity.solidArea.y = entity.worldY + entity.solidArea.y;

                //Get the objects's solid area position
                target[i].solidArea.x = target[i].worldX + target[i].solidArea.x;
                target[i].solidArea.y = target[i].worldY + target[i].solidArea.y;

                switch(entity.direction){
                    case "up":
                        entity.solidArea.y -= entity.speed;
                        if(entity.solidArea.intersects(target[i].solidArea)){
                            entity.collisionOn = true;
                            index = i;
                        }
                        break;

                    case "down":
                        entity.solidArea.y += entity.speed;
                        if(entity.solidArea.intersects(target[i].solidArea)){
                            entity.collisionOn = true;
                            index = i;
                        }
                        break;

                    case "left":
                        entity.solidArea.x -= entity.speed;
                        if(entity.solidArea.intersects(target[i].solidArea)){
                            entity.collisionOn = true;
                            index = i;
                        }
                        break;

                    case "right":
                        entity.solidArea.x += entity.speed;
                        if(entity.solidArea.intersects(target[i].solidArea)){
                            entity.collisionOn = true;
                            index = i;
                        }
                        break;
                }
                entity.solidArea.x = entity.solidAreaDefaultX;
                entity.solidArea.y = entity.solidAreaDefaultY;
                target[i].solidArea.x = target[i].solidAreaDefaultX;
                target[i].solidArea.y = target[i].solidAreaDefaultY;
            }

        }

        return index;
    }

    public void checkPlayer(Entity entity){
        // 1. Player 1
        entity.solidArea.x = entity.worldX + entity.solidArea.x;
        entity.solidArea.y = entity.worldY + entity.solidArea.y;
        gp.player1.solidArea.x = gp.player1.worldX + gp.player1.solidArea.x;
        gp.player1.solidArea.y = gp.player1.worldY + gp.player1.solidArea.y;

        if (entity.solidArea.intersects(gp.player1.solidArea)) {
            entity.collisionOn = true;

            // Se o Player 1 não for invencível, toma dano!
            if (!gp.player1.invincible) {
                gp.player1.life--;
                gp.player1.invincible = true;
                gp.playSE(5); // Toca um som (se tiver)
            }
        }
        entity.solidArea.x = entity.solidAreaDefaultX;
        entity.solidArea.y = entity.solidAreaDefaultY;
        gp.player1.solidArea.x = gp.player1.solidAreaDefaultX;
        gp.player1.solidArea.y = gp.player1.solidAreaDefaultY;

        // 2. Player 2
        entity.solidArea.x = entity.worldX + entity.solidArea.x;
        entity.solidArea.y = entity.worldY + entity.solidArea.y;
        gp.player2.solidArea.x = gp.player2.worldX + gp.player2.solidArea.x;
        gp.player2.solidArea.y = gp.player2.worldY + gp.player2.solidArea.y;

        if (entity.solidArea.intersects(gp.player2.solidArea)) {
            entity.collisionOn = true;

            if (!gp.player2.invincible) {
                gp.player2.life--;
                gp.player2.invincible = true;
                gp.playSE(5);
            }
        }
        entity.solidArea.x = entity.solidAreaDefaultX;
        entity.solidArea.y = entity.solidAreaDefaultY;
        gp.player2.solidArea.x = gp.player2.solidAreaDefaultX;
        gp.player2.solidArea.y = gp.player2.solidAreaDefaultY;
    }
    // ATAQUE DO PLAYER 1
    public void checkPlayerMonster(Player1 p1, Entity[] target) {
        for (int i = 0; i < target.length; i++) {
            if (target[i] != null) {
                // Cria a caixa do ataque baseada na posição do Player
                Rectangle attackBox = new Rectangle(p1.attackArea.x, p1.attackArea.y, p1.attackArea.width, p1.attackArea.height);

                // Cria a caixa do monstro baseada na posição do Monstro
                Rectangle monsterBox = new Rectangle(target[i].worldX + target[i].solidArea.x, target[i].worldY + target[i].solidArea.y, target[i].solidArea.width, target[i].solidArea.height);

                // Se o ataque acertou o monstro
                if (attackBox.intersects(monsterBox)) {
                    target[i].life--;
                    gp.playSE(5);

                    if (target[i].life <= 0) {
                        target[i].dying = true;
                    }
                }
            }
        }
    }

    // ATAQUE DO PLAYER 2
    public void checkPlayerMonster(Player2 p2, Entity[] target) {
        for (int i = 0; i < target.length; i++) {
            if (target[i] != null) {
                // A MÁGICA ACONTECE AQUI: Criamos uma caixa nova toda vez
                Rectangle attackBox = new Rectangle(p2.attackArea.x, p2.attackArea.y, p2.attackArea.width, p2.attackArea.height);
                Rectangle monsterBox = new Rectangle(target[i].worldX + target[i].solidArea.x, target[i].worldY + target[i].solidArea.y, target[i].solidArea.width, target[i].solidArea.height);

                if (attackBox.intersects(monsterBox)) {
                    target[i].life--;
                    gp.playSE(5);

                    if (target[i].life <= 0) {
                        target[i].dying = true;
                    }
                }
            }
        }
    }

//    public void checkPlayerNPC(Entity entity) {
//        // 1. Player 1
//        entity.solidArea.x = entity.worldX + entity.solidArea.x;
//        entity.solidArea.y = entity.worldY + entity.solidArea.y;
//        gp.player1.solidArea.x = gp.player1.worldX + gp.player1.solidArea.x;
//        gp.player1.solidArea.y = gp.player1.worldY + gp.player1.solidArea.y;
//
//        if (entity.solidArea.intersects(gp.player1.solidArea)) {
//            entity.collisionOn = true; // Apenas bloqueia, sem tirar vida
//        }
//        entity.solidArea.x = entity.solidAreaDefaultX;
//        entity.solidArea.y = entity.solidAreaDefaultY;
//        gp.player1.solidArea.x = gp.player1.solidAreaDefaultX;
//        gp.player1.solidArea.y = gp.player1.solidAreaDefaultY;
//
//        // 2. Player 2
//        entity.solidArea.x = entity.worldX + entity.solidArea.x;
//        entity.solidArea.y = entity.worldY + entity.solidArea.y;
//        gp.player2.solidArea.x = gp.player2.worldX + gp.player2.solidArea.x;
//        gp.player2.solidArea.y = gp.player2.worldY + gp.player2.solidArea.y;
//
//        if (entity.solidArea.intersects(gp.player2.solidArea)) {
//            entity.collisionOn = true;
//        }
//        entity.solidArea.x = entity.solidAreaDefaultX;
//        entity.solidArea.y = entity.solidAreaDefaultY;
//        gp.player2.solidArea.x = gp.player2.solidAreaDefaultX;
//        gp.player2.solidArea.y = gp.player2.solidAreaDefaultY;
//    }

    }


