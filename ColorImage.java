import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

import javax.imageio.ImageIO;

import java.awt.Color;
import  java.awt.image.BufferedImage;

public class ColorImage {
    int width;
    int height;
    int depth;
    int pixel[][][]; 

    public ColorImage(String filename) throws FileNotFoundException, IOException{
        File file = new File("queryImages/" + filename); 
        //System.out.println("File path: " + file.getAbsolutePath()); //This is a command for testing
        BufferedImage image = ImageIO.read(file); 

        this.width = image.getWidth(); 
        this.height = image.getHeight(); 
        this.pixel = new int[width][height][3]; 
        //System.out.println(width + " " + height); //Testing command
        for( int row = 0; row < height; row++){ 
            for(int col = 0; col < width; col++){ 
               int rgb = image.getRGB(col,row);

               Color color = new Color(rgb); 
               pixel[col][row][0] = color.getRed(); 
               pixel[col][row][1] = color.getGreen(); 
               pixel[col][row][2] = color.getBlue(); 
            } 
        } 


       // try (BufferedReader readFile =new BufferedReader( new FileReader(filename))){ 
         /*   readFile.readLine(); //skipps P3 text
            String line = readFile.readLine();
            StringTokenizer lineread = new StringTokenizer(line); 
            width = Integer.valueOf(lineread.nextToken()); 
            height = Integer.valueOf(lineread.nextToken()); 
            depth = Integer.valueOf(readFile.readLine());
       ;

           this.pixel = new int[height][width][3];

           for( int row = 0; row < height; row++){ 
            for(int col = 0; col < width; col++){ 
                String[] pixelvalues = readFile.readLine().split(" "); 
              for(int color = 0; color < 3; color ++){ 
                pixel[row][col][color] = Integer.parseInt(pixelvalues[color]); 

              }
            }
            */ 
           
          //
          


    }

    public int[] getPixel(int i, int j){
        return pixel[i][j]; 
    }

    public void reduceColor(int d){
        for (int i = 0; i < width; i++){ //traverses image
            for (int j = 0; j < height; j++){
                int[] pix = getPixel(i, j); //gets pixel
                int red = pix[0]; //gets the pixel colour values
                int green = pix[1];      
                int blue = pix[2];
                red = red >> (8-d); //reduce
                green = green >> (8-d);
                blue = blue >> (8-d);


                pixel[i][j][0] = red; 
                pixel[i][j][1] = green; 
                pixel[i][j][2] = blue; 

            }
        }
    }

    public int getWidth(){ 
        return width; 
    }

    public int getHeight(){ 
        return height; 
    }

    public int  getDepth(){ 
        return depth; 
    }
}
