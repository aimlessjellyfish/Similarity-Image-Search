import java.io.File;
import java.io.IOException;
import java.util.PriorityQueue;

public class SimilaritySearch {
    //Test command:
    //Remember to use javac SimilaritySearch.java to compile
    //java SimilaritySearch q01.jpg imageDataset2_15_20
    public static void main(String[] args) throws IOException{

        if(args.length != 2){ 
            System.out.println("You must specify 2 arguments, the image filename and the image dataset directory");
            return; 
        }
        
        String imagefileName = args[0]; 
        String imageDatasetDirectory = args[1];

        //getting color histogram from image
        ColorImage queryImage = new ColorImage(imagefileName);
        ColorHistogram queryHistogram = new ColorHistogram(3); //3 bits
        queryHistogram.setImage(queryImage);
        queryHistogram.createImageHistogram(); 
        //queryHistogram.ColorHistogramWriter(imagefileName + ".txt");

        //ColorHistogram queryhistogram  = new ColorHistogram(imagefileName); 

        File imageDataset = new File(imageDatasetDirectory); 
        File[] allDataFiles =  imageDataset.listFiles(); 

        PriorityQueue<HistogramPriority> priorityQueue = new PriorityQueue<>();

        for(File dataFile: allDataFiles){ 
            if(dataFile.getName().endsWith(".jpg")){ 
                //System.out.println("File path: " + dataFile.getAbsolutePath()); //command for testing
                //System.out.println(dataFile.getName() + ".txt"); //command for testing
                ColorHistogram datasetHistogram = new ColorHistogram(dataFile.getPath() + ".txt");
                Double similarityComparison = queryHistogram.compare(datasetHistogram); 
                priorityQueue.add(new HistogramPriority(datasetHistogram, similarityComparison));
            }
        }
        
        System.out.println("These are the 5 most similar images to the query image");

        for( int i = 0; i < 5; i++){ 
            HistogramPriority similar = priorityQueue.poll(); 
            //System.out.print(similar.getSimilarity()); //command for testing
            System.out.println(similar.getName());
        }

    }

    /*private static int[] getHistogramFromText(String fileToread) throws IOException{ 
        try(BufferedReader readFile= new BufferedReader(new FileReader(fileToread))){
            String line; 
            LinkedList<String> storeNumbers = new LinkedList<>();
            while( (line = readFile.readLine()) != null ) { 
                String[] storeNumbers1 = line.trim().split(" "); 


               for(String number: storeNumbers){ 
                storeNumbers.add(number); 
               }
        }

       int[] queryHistogram = new int[storeNumbers.size()]; 

       for( int i = 0; i < queryHistogram.length;i++){ 
        queryHistogram[i] = Integer.parseInt(storeNumbers.poll()); 
       }
       return queryHistogram; 


        }
    }*/

}