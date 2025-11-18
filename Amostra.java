
public class Amostra {
    public double[] input;
    public int label;
    public int grupo = 0;
    public double[] distancia = new double[3];
    public boolean hasChange = false;
    public boolean isCentroid = false;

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
