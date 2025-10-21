
public class Amostra {
    public double[] input;
    public int label;  // Mudado de double[] output para int label
    
    Amostra(double[] input, int label){
        this.input = input.clone();
        this.label = label;
    }
    
    Amostra(){}
    
    public void printAmostra(){
        for(int i=0; i<input.length; i++){
            System.out.print(input[i]+" ");
        }
        System.out.println(" | Label: " + label);
    }
}
