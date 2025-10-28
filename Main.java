import java.util.*;

public class Main {

    // Configurações padrão: valores de K e seeds para 6 execuções
    private static final int[] K_VALUES = new int[]{1, 3, 5, 7, 9};
    private static final long[] SEEDS = new long[]{42L, 43L, 44L, 45L, 46L, 47L};

    public static void main(String[] args) {
        Reader rd = new Reader();
        Amostra[] dados = rd.readDataSet();

        // Executa os 4 métodos de distância
        runAllDistances(dados);
    }

    private enum Dist {
        MANHATTAN, EUCLIDEAN, MINKOWSKI3, MINKOWSKI4
    }

    private static void runAllDistances(Amostra[] dados) {
        // Para armazenar a média por K (linhas) e metodo (colunas) para a tabela final
        double[][] meanByKAndMethod = new double[K_VALUES.length][Dist.values().length];

        for (Dist dist : Dist.values()) {
            // Tabela por metodo: linhas K, colunas execuções + média
            double[][] acc = new double[K_VALUES.length][SEEDS.length];

            for (int kIdx = 0; kIdx < K_VALUES.length; kIdx++) {
                int k = K_VALUES[kIdx];
                for (int s = 0; s < SEEDS.length; s++) {
                    long seed = SEEDS[s];
                    double a = runOneHoldout(dados, dist, k, seed);
                    acc[kIdx][s] = a;
                }
            }

            // imprime a tabela por metodo e calcula médias por linha e média geral
            double[] rowMeans = new double[K_VALUES.length];
            double overallSum = 0.0;
            int overallCount = 0;

            System.out.println();
            System.out.println("================ Tabela de Acurácia - Método: " + methodName(dist) + " ================");
            // Cabeçalho
            System.out.printf(Locale.US, "%8s", "K");
            for (int i = 0; i < SEEDS.length; i++) {
                System.out.printf(Locale.US, "%12s", "Exec#" + (i + 1));
            }
            System.out.printf(Locale.US, "%12s%n", "Média");

            for (int kIdx = 0; kIdx < K_VALUES.length; kIdx++) {
                double sum = 0.0;
                System.out.printf(Locale.US, "%8d", K_VALUES[kIdx]);
                for (int s = 0; s < SEEDS.length; s++) {
                    System.out.printf(Locale.US, "%12.2f", acc[kIdx][s] * 100.0);
                    sum += acc[kIdx][s];
                    overallSum += acc[kIdx][s];
                    overallCount++;
                }
                rowMeans[kIdx] = sum / SEEDS.length;
                // guarda na matriz para a tabela final
                meanByKAndMethod[kIdx][dist.ordinal()] = rowMeans[kIdx];
                System.out.printf(Locale.US, "%12.2f%n", rowMeans[kIdx] * 100.0);
            }

            double overallMean = overallSum / overallCount;
            System.out.println("----------------------------------------------------------------------------");
            System.out.printf(Locale.US, "%8s", "MÉDIA");
            for (int i = 0; i < SEEDS.length - 1; i++) System.out.printf(Locale.US, "%12s", "");
            System.out.printf(Locale.US, "%24.2f%n", overallMean * 100.0);
        }

        // Tabela final (tipo tabela 4): linhas K e colunas métodos (células = média das 6 execuções)
        System.out.println();
        System.out.println("================ Tabela Final (média das 6 execuções) ================");
        System.out.printf(Locale.US, "%8s", "K");
        for (Dist dist : Dist.values()) {
            System.out.printf(Locale.US, "%15s", shortMethodName(dist));
        }
        System.out.println();
        for (int kIdx = 0; kIdx < K_VALUES.length; kIdx++) {
            System.out.printf(Locale.US, "%8d", K_VALUES[kIdx]);
            for (int m = 0; m < Dist.values().length; m++) {
                System.out.printf(Locale.US, "%15.2f", meanByKAndMethod[kIdx][m] * 100.0);
            }
            System.out.println();
        }
    }

    private static String methodName(Dist d) {
        switch (d) {
            case MANHATTAN: return "Distância Manhattan";
            case EUCLIDEAN: return "Distância Euclidiana";
            case MINKOWSKI3: return "Distância de Minkowski (p=3)";
            case MINKOWSKI4: return "Distância de Minkowski (p=4)";
            default: return d.name();
        }
    }

    private static String shortMethodName(Dist d) {
        switch (d) {
            case MANHATTAN: return "Manhattan";
            case EUCLIDEAN: return "Euclid.";
            case MINKOWSKI3: return "Mink p=3";
            case MINKOWSKI4: return "Mink p=4";
            default: return d.name();
        }
    }

    // Uma execução de holdout estratificado 80/20 com seed fixa
    private static double runOneHoldout(Amostra[] dados, Dist dist, int k, long seed) {
        // Estratificar por label
        Map<Integer, List<Amostra>> porClasse = new HashMap<>();
        for (Amostra a : dados) porClasse.computeIfAbsent(a.label, kk -> new ArrayList<>()).add(a);

        List<Amostra> treino = new ArrayList<>();
        List<Amostra> teste = new ArrayList<>();

        Random rnd = new Random(seed);
        for (Map.Entry<Integer, List<Amostra>> e : porClasse.entrySet()) {
            List<Amostra> lst = new ArrayList<>(e.getValue());
            Collections.shuffle(lst, rnd);
            int split = (int) Math.round(lst.size() * 0.8);
            treino.addAll(lst.subList(0, split));
            teste.addAll(lst.subList(split, lst.size()));
        }

        // Avaliar
        int acertos = 0;
        for (Amostra t : teste) {
            int yhat = knnPredict(t, treino, dist, k);
            if (yhat == t.label) acertos++;
        }
        return teste.isEmpty() ? 0.0 : (acertos / (double) teste.size());
    }

    // KNN: voto majoritário com desempate por menor somatório das distâncias e, persistindo, menor rótulo
    private static int knnPredict(Amostra alvo, List<Amostra> treino, Dist dist, int k) {
        // Calcula todas as distâncias
        List<Neighbor> viz = new ArrayList<>(treino.size());
        for (Amostra a : treino) {
            double d = distance(alvo.input, a.input, dist);
            viz.add(new Neighbor(a.label, d));
        }
        // Ordena por distância crescente
        viz.sort(Comparator.comparingDouble(n -> n.dist));
        int kk = Math.min(k, viz.size());
        // Conta votos e soma distâncias por classe entre os k primeiros
        Map<Integer, Integer> votos = new HashMap<>();
        Map<Integer, Double> somaDist = new HashMap<>();
        for (int i = 0; i < kk; i++) {
            Neighbor n = viz.get(i);
            votos.put(n.label, votos.getOrDefault(n.label, 0) + 1);
            somaDist.put(n.label, somaDist.getOrDefault(n.label, 0.0) + n.dist);
        }
        // Seleciona classe com mais votos; desempata por menor somaDist; depois por menor label
        int bestLabel = -1; int bestVotos = -1; double bestSoma = Double.POSITIVE_INFINITY;
        for (Map.Entry<Integer, Integer> e : votos.entrySet()) {
            int lbl = e.getKey();
            int v = e.getValue();
            double s = somaDist.getOrDefault(lbl, Double.POSITIVE_INFINITY);
            if (v > bestVotos || (v == bestVotos && (s < bestSoma || (s == bestSoma && lbl < bestLabel)))) {
                bestVotos = v; bestSoma = s; bestLabel = lbl;
            }
        }
        return bestLabel;
    }

    private static class Neighbor {
        int label; double dist;
        Neighbor(int label, double dist) { this.label = label; this.dist = dist; }
    }

    private static double distance(double[] a, double[] b, Dist d) {
        switch (d) {
            case MANHATTAN:
                return manhattan(a, b);
            case EUCLIDEAN:
                return euclidean(a, b);
            case MINKOWSKI3:
                return minkowski(a, b, 3);
            case MINKOWSKI4:
                return minkowski(a, b, 4);
            default:
                return euclidean(a, b);
        }
    }

    private static double manhattan(double[] a, double[] b) {
        double sum = 0.0;
        for (int i = 0; i < a.length; i++) sum += Math.abs(a[i] - b[i]);
        return sum;
    }

    private static double euclidean(double[] a, double[] b) {
        double sum = 0.0;
        for (int i = 0; i < a.length; i++) { double d = a[i] - b[i]; sum += d * d; }
        return Math.sqrt(sum);
        
    }

    private static double minkowski(double[] a, double[] b, int p) {
        double sum = 0.0;
        for (int i = 0; i < a.length; i++) sum += Math.pow(Math.abs(a[i] - b[i]), p);
        return Math.pow(sum, 1.0 / p);
    }
}