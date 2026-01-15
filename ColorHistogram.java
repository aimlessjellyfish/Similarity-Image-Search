import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.io.BufferedWriter;
import java.io.FileWriter;

public class ColorHistogram {
    int bits;
    ColorImage image;
    double[] histogram;
    String fileName;

    public ColorHistogram(int d){
        this.bits = d;
        double bins = Math.pow(2, d*3);
        this.histogram = new double[(int)bins];
    }

    public ColorHistogram(String filename) throws IOException{
        this.fileName = filename;
        BufferedReader readFile = new BufferedReader(new FileReader(filename));
        String bins = readFile.readLine(); //gets number of bins
        this.histogram = new double[Integer.valueOf(bins)];
        
        String line;
        ArrayList<Integer> histo = new ArrayList<Integer>();
        while ((line = readFile.readLine()) != null){
            String[] array = line.split(" ");
            //System.out.println(array.length); //command for testing
            for (int i = 0; i < array.length; i++){
                histo.add(Integer.valueOf(array[i]));
                /*int hist_length = histogram.length + i;
                this.histogram[hist_length] = Integer.valueOf(array[i]);*/
            }
        }
        
        for (int i = 0; i < histo.size(); i++){ //convert arraylist to histogram array
            histogram[i] = histo.get(i);
        }
        readFile.close();
    }

    public void setImage(ColorImage image){
        this.image = image;
    } 

    public double[] getHistogram(){ //divide each entry by total pixel num -> sum of all values = 1
        
        double total = 0;
        for (int i = 0; i < histogram.length; i++){
            total = total + histogram[i];
        }

        double bins = Math.pow(2, 3*3);
        double[] norm_hist = new double[(int)bins];

        if (histogram.length != bins){
            throw new IndexOutOfBoundsException();
        }

        for (int i = 0; i < histogram.length; i++){
            norm_hist[i] = histogram[i]/total;
        }
        //System.out.println(norm_hist); //test
        return norm_hist;
    }

    public double compare(ColorHistogram hist) throws IndexOutOfBoundsException{
        double[] otherHist = hist.getHistogram();
        double[] normalizedHist = this.getHistogram();
        //System.out.println(otherHist); //test
        /*for (double e: normalizedHist){ //test
            System.out.println(e);
        }*/

        if (otherHist.length != normalizedHist.length){
            throw new IndexOutOfBoundsException();
        }
        double sum = 0;

        for (int i = 0; i < histogram.length; i++){
            sum = sum + smaller(otherHist[i], normalizedHist[i]);
        }
        //System.out.println(sum); //test
        return sum;
    }

    public void ColorHistogramWriter(String filename) throws IOException{
        BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(filename));
        int len = histogram.length;
        bufferedWriter.write(Integer.toString(len));
        bufferedWriter.newLine();
        for (double d: histogram){
            int number = (int) d;
            bufferedWriter.write(Integer.toString(number) + " ");
        }
        bufferedWriter.close();
    }

    public void createImageHistogram(){
        for (int i = 0; i < histogram.length; i++){
            histogram[i] = 0;
        }
        
        image.reduceColor(bits);

        for (int i = 0; i < image.getWidth(); i++){
            for (int j = 0; j < image.getHeight(); j++){
                int[] pix = image.getPixel(i, j);
                int red = pix[0];
                int green = pix[1];      
                int blue = pix[2];
                int index = (red << (2 * bits)) + (green << bits) + blue;
                histogram[index]++;
                //System.out.println(red + ", " + green + ", " + blue); // test command
            }
        }
    }

    public double smaller(double d1, double d2){
        if (d1 > d2){
            return d2;
        }
        else{
            return d1;
        }
    }

    public String getName(){
        return fileName;
    }

}
