import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Reader {

    public Amostra[] readDataSet() {
        Amostra amostras[] = new Amostra[272];
        double input[] = new double[5];

        try {
            FileReader file = new FileReader("ecoli.data");
            BufferedReader fr = new BufferedReader(file);
            String line;
            int amostra = 0;
            while ((line = fr.readLine()) != null) {
                String[] s = line.split("\\s+");
                
                int label = -1;  // Valor padrão inválido
                for(int i=1; i<s.length; i++){
                    if(i==(s.length-1)){
                        switch(s[i]){
                            case "cp":
                                label = 0;
                                break;
                            case "im":
                                label = 1;
                                break;
                            case "pp":
                                label = 2;
                                break;
                            default:
                                throw new IllegalArgumentException("Classe desconhecida: " + s[i] + " na linha " + (amostra+1));
                        }
                    }else{
                        input[i-1] = Double.parseDouble(s[i]);
                    }
                }
                amostras[amostra] = new Amostra(input, label);
                amostra++;
            }

            file.close();
        } catch (IOException e) {
            System.err.printf("Erro na abertura do arquivo: %s.\n", e.getMessage());
        }
        return amostras;
    }
/* 

 private void normalizer(Amostra[] amostras) {        
     for(int x=0; x<amostras[0].input.length; x++){
            
            int imax=0, imin=0;
            
            for(int i=1; i<amostras.length; i++){
                if(amostras[imax].input[x]<amostras[i].input[x]) imax = i;
                if(amostras[imin].input[x]>amostras[i].input[x]) imin = i;
            }
            float xmin = (float)amostras[imin].input[x];
            float xmax = (float)amostras[imax].input[x];
            if(xmin != xmax){
                if(xmin == 0) xmin = 0.005f;
                
                for(int i=0; i<amostras.length; i++){
                    amostras[i].input[x] = (amostras[i].input[x]-xmin)/(xmax-xmin);
                }
            }
        }
    }
    */
}
