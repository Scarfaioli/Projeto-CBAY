import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Reader {

    public Amostra[] readDataSet() {
        Amostra amostras[] = new Amostra[150];
        double input[] = new double[4];

        try {
            FileReader file = new FileReader("iris_encoded.data");
            BufferedReader fr = new BufferedReader(file);
            String line;
            int amostra = 0;
            while ((line = fr.readLine()) != null) {
                String[] s = line.split("\\s+");
                
                int label = -1;  // Valor padrão inválido
                for(int i=1; i<s.length; i++){
                    if(i==(s.length-1)){
                        switch(s[i]){
                            case "1":
                                label = 0;
                                break;
                            case "2":
                                label = 1;
                                break;
                            case "3":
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
}
