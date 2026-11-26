package tile;

import main.GamePanel;
import main.UtilityTool;

import java.awt.Graphics2D;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;

public class TileManager {
    GamePanel gp;
    public Tile[] tile; //criamos um array de blocos("tiles")
    public int mapTileNum[][];

    //CONSTRUTOR:
    public TileManager(GamePanel gp){
        this.gp = gp;

        tile = new Tile[10]; //significa que terão 10 tipos diferentes de tiles
        mapTileNum = new int [gp.maxWorldCol][gp.maxWorldRow];
        
        getTileImage();
        loadMap();
    }

    public void getTileImage(){

            setup(0, "grass", false);
            setup(1, "wall", true);
            setup(2, "water", true);
            setup(3, "earth", false);
            setup(4, "tree", true);
            setup(5, "sand", false);

        
    }

    public void setup(int index, String imageName, boolean collision){
        UtilityTool uTool = new UtilityTool();

        try{

            tile[index] = new Tile();
            tile[index].image = ImageIO.read(getClass().getResourceAsStream("/tiles/" + imageName +".png"));
            tile[index].image = uTool.scaleImage(tile[index].image, gp.tileSize, gp.tileSize);
            tile[index].collision = collision; 

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void loadMap(){

        try{
            InputStream is = getClass().getResourceAsStream("/maps/WorldMap.txt");
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
        
            int col = 0;
            int row = 0;

            while(col < gp.maxWorldCol  && row < gp.maxWorldRow){
                String line = br.readLine();

                while(col < gp.maxWorldCol){
                    String numbers[] = line.split(" ");
                    int num = Integer.parseInt(numbers[col]);

                    mapTileNum[col][row] = num;
                    col++;
                }
                if(col == gp.maxWorldCol){
                    col = 0;
                    row++;
                }
            }
            br.close();
        }catch(Exception e){
            e.printStackTrace();  //se acontecer algum erro no carregamento do mapa aparece a mensagem no terminal.
        }
    }

    public void draw(Graphics2D g2) {

        int worldCol = 0;
        int worldRow = 0;

        while(worldCol < gp.maxWorldCol && worldRow < gp.maxWorldRow){

            int tileNum = mapTileNum[worldCol][worldRow];

            int worldX = worldCol * gp.tileSize;
            int worldY = worldRow * gp.tileSize;

            int screenX = worldX - gp.cameraX + gp.screenWidth / 2;
            int screenY = worldY - gp.cameraY + gp.screenHeight / 2;

            //Esse if serve para desenhar somente os tiles que estão próximos da câmera, evitando percorrer 
            //e desenhar partes do mapa que estão fora da tela.
            if(worldX > gp.cameraX - gp.screenWidth / 2 - gp.tileSize &&
                worldX < gp.cameraX + gp.screenWidth / 2 + gp.tileSize &&
                worldY > gp.cameraY - gp.screenHeight / 2 - gp.tileSize &&
                worldY < gp.cameraY + gp.screenHeight / 2 + gp.tileSize){

                    g2.drawImage(tile[tileNum].image, screenX, screenY, null);
            }
            
            worldCol ++;

            if(worldCol == gp.maxWorldCol){
                worldCol  = 0;
                worldRow++;

            }
        }
    }
}
