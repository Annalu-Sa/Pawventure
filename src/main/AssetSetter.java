package main;

import entity.Monster;
import object.OBJ_Key;
import object.OBJ_Chest;
import object.OBJ_Door;
import object.OBJ_OssoSagrado;
import entity.NPC_cat;

public class AssetSetter {
    
    GamePanel gp;

    public AssetSetter(GamePanel gp){
        this.gp = gp;
    }

    //INSTANCIAR OBJETOS E COLOCÁ-LOS NO MAPA
    public void setObject(){
        gp.obj[0] = new OBJ_Key(gp);
        gp.obj[0].worldX = 23 * gp.tileSize; //COLUNA 23(24-1 pq começa em 0) no WorldMap.txt
        gp.obj[0].worldY = 7 * gp.tileSize; //FILEIRA 7(8-1) no WorldMap.txt

        gp.obj[1] = new OBJ_Key(gp);
        gp.obj[1].worldX = 23 * gp.tileSize;//coluna
        gp.obj[1].worldY = 40 * gp.tileSize;//fileira
    
        gp.obj[2] = new OBJ_Key(gp);
        gp.obj[2].worldX = 38 * gp.tileSize;//coluna
        gp.obj[2].worldY = 8 * gp.tileSize;//fileira

        //Primeira porta
        gp.obj[3] = new OBJ_Door(gp);
        gp.obj[3].worldX = 12 * gp.tileSize;//coluna
        gp.obj[3].worldY = 22 * gp.tileSize;//fileira

        //Segunda porta
        gp.obj[4] = new OBJ_Door(gp);
        gp.obj[4].worldX = 9 * gp.tileSize;//coluna
        gp.obj[4].worldY = 28 * gp.tileSize;//fileira

        //Terceira porta
        gp.obj[5] = new OBJ_Door(gp);
        gp.obj[5].worldX = 10 * gp.tileSize;//coluna
        gp.obj[5].worldY = 13 * gp.tileSize;//fileira

//        gp.obj[6] = new OBJ_Chest(gp);
//        gp.obj[6].worldX = 10 * gp.tileSize;//coluna
//        gp.obj[6].worldY = 7 * gp.tileSize;//fileira

        gp.obj[7] = new OBJ_OssoSagrado(gp);
        gp.obj[7].worldX = 10 * gp.tileSize;//coluna
        gp.obj[7].worldY = 10 * gp.tileSize;//fileira
    }
    public void setNPC(){
        gp.npc[0] = new NPC_cat(gp);
        gp.npc[0].worldX = gp.tileSize * 23;
        gp.npc[0].worldY = gp.tileSize * 20;
    }
    public void setMonster() {
        gp.monster[0] = new Monster(gp);
        gp.monster[0].worldX = gp.tileSize * 23;//coluna
        gp.monster[0].worldY = gp.tileSize * 21;//fileira

        gp.monster[1] = new Monster(gp);
        gp.monster[1].worldX = gp.tileSize * 25;
        gp.monster[1].worldY = gp.tileSize * 23;

        gp.monster[2] = new Monster(gp);
        gp.monster[2].worldX = gp.tileSize * 12;
        gp.monster[2].worldY = gp.tileSize * 20;
    }
}
