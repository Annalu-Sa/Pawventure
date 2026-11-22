package object;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_OssoSagrado extends SuperObject{
    public OBJ_OssoSagrado(){

        name = "OssoSagrado";
        try{
            image = ImageIO.read(getClass().getResourceAsStream("/objects/osso.png"));

        }catch(IOException e){
            e.printStackTrace();
        }
        collision = true;
    }
}
