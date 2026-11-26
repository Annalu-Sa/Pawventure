package main;

import java.awt.image.BufferedImage;
import java.awt.Graphics2D;

//Escalar as imagens com antecedência para graphics 2d poder pular essa etapa
    //melhorar desempenho de renderização
//create a new class to scale all these buffer images
public class UtilityTool {

    public BufferedImage scaleImage(BufferedImage original, int width, int height){

            BufferedImage scaleImage = new BufferedImage (width, height, original.getType()); //tela em branco q vc instancia width and height
            Graphics2D g2 = scaleImage.createGraphics(); //independente do que o g2 vai desenhar será salvo em scaled image
            g2.drawImage(original, 0, 0, width, height, null);
            g2.dispose();

            return scaleImage;
    }
}
