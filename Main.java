import java.util.*;

/**
 * Main
 */
public class Main {

    // Classe interna para armazenar estatísticas de cada classe
    static class Stats {
        double[] mu;      // Médias
        double[] var;     // Variâncias
        double prior;     // Probabilidade a priori
    }

    public static void main(String[] args) {
        Reader rd = new Reader();
        Amostra[] amostras = rd.readDataSet();

        classificadorBayesCorreto(amostras);
    }

    private static void classificadorBayesCorreto(Amostra[] amostras) {
        // Embaralhar os dados para melhor generalização
        Random rnd = new Random(42);
        List<Amostra> lista = new ArrayList<>(Arrays.asList(amostras));
        Collections.shuffle(lista, rnd);
        Amostra[] dados = lista.toArray(new Amostra[0]);
        
        // Dividir em treino (80%) e teste (20%)
        int split = (int)(dados.length * 0.8);
        Amostra[] treino = Arrays.copyOfRange(dados, 0, split);
        Amostra[] teste = Arrays.copyOfRange(dados, split, dados.length);
        
        System.out.println("Conjunto de treino: " + treino.length + " amostras");
        System.out.println("Conjunto de teste: " + teste.length + " amostras");
        
        // Treinar para cada uma das 3 classes
        int nFeat = dados[0].input.length;
        Stats[] stats = new Stats[3];
        for (int c = 0; c < 3; c++) {
            stats[c] = treinaClasse(treino, c, nFeat);
            System.out.println("Classe " + c + " - Prior: " + stats[c].prior);
        }
        
        // Testar e calcular métricas
        int erros = 0;
        int[][] matrizConfusao = new int[3][3];  // [verdadeira][predita]
        
        for (Amostra a : teste) {
            int yhat = predicao(a, stats);
            matrizConfusao[a.label][yhat]++;
            if (yhat != a.label) {
                erros++;
            }
        }
        
        double acuracia = 1.0 - erros / (double) teste.length;
        System.out.println("\n=== RESULTADOS ===");
        System.out.println("Erros: " + erros + " / " + teste.length);
        System.out.println("Acurácia: " + String.format("%.2f%%", acuracia * 100));
        
        System.out.println("\n=== MATRIZ DE CONFUSÃO ===");
        System.out.println("        Predito");
        System.out.println("          0    1    2");
        for (int i = 0; i < 3; i++) {
            System.out.print("Real " + i + " | ");
            for (int j = 0; j < 3; j++) {
                System.out.printf("%4d ", matrizConfusao[i][j]);
            }
            System.out.println();
        }
    }

    /**
     * Treina os parâmetros (média, variância e prior) para uma classe específica
     */
    private static Stats treinaClasse(Amostra[] treino, int label, int nFeatures) {
        // Filtrar amostras da classe
        List<Amostra> cls = new ArrayList<>();
        for (Amostra a : treino) {
            if (a.label == label) {
                cls.add(a);
            }
        }
        
        if (cls.isEmpty()) {
            throw new IllegalStateException("Nenhuma amostra encontrada para a classe " + label);
        }

        Stats st = new Stats();
        st.mu = new double[nFeatures];
        st.var = new double[nFeatures];

        // Calcular média
        for (Amostra a : cls) {
            for (int j = 0; j < nFeatures; j++) {
                st.mu[j] += a.input[j];
            }
        }
        for (int j = 0; j < nFeatures; j++) {
            st.mu[j] /= cls.size();
        }

        // Calcular variância (estimativa ML)
        for (Amostra a : cls) {
            for (int j = 0; j < nFeatures; j++) {
                double d = a.input[j] - st.mu[j];
                st.var[j] += d * d;
            }
        }
        for (int j = 0; j < nFeatures; j++) {
            st.var[j] /= cls.size();
            // Suavização para evitar variância zero
            st.var[j] = Math.max(st.var[j], 1e-12);
        }

        // Calcular probabilidade a priori
        st.prior = (double) cls.size() / treino.length;
        
        return st;
    }

    /**
     * Calcula log da densidade Gaussiana
     */
    private static double logGauss(double x, double mu, double var) {
        // log N(x|mu, var) = -0.5 * [log(2πvar) + (x-mu)²/var]
        return -0.5 * (Math.log(2 * Math.PI * var) + ((x - mu) * (x - mu)) / var);
    }

    /**
     * Faz predição da classe usando Naive Bayes com log-probabilidades
     */
    private static int predicao(Amostra a, Stats[] stats) {
        double best = Double.NEGATIVE_INFINITY;
        int bestC = -1;
        
        for (int c = 0; c < stats.length; c++) {
            // Começar com log do prior
            double lp = Math.log(stats[c].prior);
            
            // Somar log das densidades Gaussianas (começa em 0, não em 1!)
            for (int j = 0; j < a.input.length; j++) {
                lp += logGauss(a.input[j], stats[c].mu[j], stats[c].var[j]);
            }
            
            if (lp > best) {
                best = lp;
                bestC = c;
            }
        }
        //qwertyuiopiytrewertyuiop
        return bestC;
    }

}