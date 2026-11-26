package object;

import javax.imageio.ImageIO;
import java.io.IOException;
import main.GamePanel;

public class OBJ_OssoSagrado extends SuperObject{

    GamePanel gp;

    public OBJ_OssoSagrado(GamePanel gp){

        this.gp = gp;
        name = "OssoSagrado";
        try{
            image = ImageIO.read(getClass().getResourceAsStream("/objects/osso.png"));
            uTool.scaleImage(image, gp.tileSize, gp.tileSize);

        }catch(IOException e){
            e.printStackTrace();
        }
        collision = true;
    }
}
