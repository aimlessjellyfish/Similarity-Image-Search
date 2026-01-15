//import java.util.PriorityQueue; 

class HistogramPriority implements Comparable<HistogramPriority> { 
    ColorHistogram name; 
    double priority; 
    double similarity; 

    public HistogramPriority(ColorHistogram name, double priority){ 
        this.name = name; 
        this.priority = priority; 
    }

    @Override
    public int compareTo(HistogramPriority other){ 
        return Double.compare(other.priority, this.priority); 
    }

    public String getName(){ 
        return this.name.getName(); 
    }

    public double getSimilarity(){
        return priority;
    }
}