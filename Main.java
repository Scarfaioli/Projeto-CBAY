import java.util.*;

/**
 * Main
 */
public class Main {

    public static void main(String[] args) {
        Reader rd = new Reader();
        Amostra[] amostras = rd.readDataSet();
        kmeoids(amostras);
    }

    private static void kmeoids(Amostra[] amostras) {
        final int K = 3;
        Random rnd = new Random();

        Amostra[] medoids = new Amostra[K];
        HashSet<Integer> usados = new HashSet<>();
        for (int i = 0; i < K; i++) {
            int idx;

            do {
                idx = rnd.nextInt(amostras.length);
            } while (usados.contains(idx));

            usados.add(idx);
            medoids[i] = amostras[idx];
            medoids[i].grupo = i;
                medoids[i].isCentroid = true;
        }

        boolean changed;
        int maxIter = 100;
        int iter = 0;
        do {
            changed = false;
            iter++;

            for (Amostra a : amostras) {
                Arrays.fill(a.distancia, Double.POSITIVE_INFINITY);
                a.isCentroid = false;
            }
            for (int i = 0; i < K; i++) {
                medoids[i].isCentroid = true;
                medoids[i].grupo = i;
            }

            // 2) Calcula distâncias aos medoides e atribui grupos
            for (int i = 0; i < K; i++) {
                Amostra centroide = medoids[i];
                for (Amostra amostra : amostras) {
                    double d = calcularDistanciaEuclidiana(centroide, amostra);
                    amostra.distancia[i] = d;
                }
            }

            for (Amostra amostra : amostras) {
                double menor = Double.POSITIVE_INFINITY;
                int g = 0;
                for (int j = 0; j < K; j++) {
                    if (amostra.distancia[j] < menor) {
                        menor = amostra.distancia[j];
                        g = j;
                    }
                }
                if (amostra.grupo != g) {
                    changed = true; // houve mudança de atribuição
                    amostra.grupo = g;
                }
            }

            // 3) Recalcula os novos medoides (um por grupo)
            Amostra[] novosMedoides = new Amostra[K];
            for (int g = 0; g < K; g++) {
                // Coleta membros do grupo g
                List<Amostra> membros = new ArrayList<>();
                for (Amostra a : amostras) {
                    if (a.grupo == g) membros.add(a);
                }
                if (membros.isEmpty()) {
                    // grupo vazio: reatribui medoide aleatoriamente
                    int idx;
                    do { idx = rnd.nextInt(amostras.length); } while (Arrays.asList(medoids).contains(amostras[idx]));
                    novosMedoides[g] = amostras[idx];
                } else {
                    // escolhe o elemento com menor soma de distâncias dentro do grupo
                    double melhorSoma = Double.POSITIVE_INFINITY;
                    Amostra melhor = membros.get(0);
                    for (Amostra candidato : membros) {
                        double soma = 0.0;
                        for (Amostra outro : membros) {
                            soma += calcularDistanciaEuclidiana(candidato, outro);
                        }
                        if (soma < melhorSoma) {
                            melhorSoma = soma;
                            melhor = candidato;
                        }
                    }
                    novosMedoides[g] = melhor;
                }
            }

            // 4) Verifica se houve mudança de medoides
            for (int g = 0; g < K; g++) {
                if (medoids[g] != novosMedoides[g]) {
                    changed = true;
                }
                medoids[g] = novosMedoides[g];
            }

        } while (changed && iter < maxIter);

        // Após convergência: imprime resultado do agrupamento e matriz de confusão
        imprimirResultadosEAcuracia(amostras, 3);
    }

    private static void imprimirResultadosEAcuracia(Amostra[] amostras, int K) {
        // Mapeia cada grupo para o rótulo (label) mais frequente
        int[][] contagemGrupoLabel = new int[K][K];
        for (Amostra a : amostras) {
            if (a.label >= 0 && a.label < K) {
                contagemGrupoLabel[a.grupo][a.label]++;
            }
        }
        int[] mapaGrupoParaLabel = new int[K];
        for (int g = 0; g < K; g++) {
            int melhorLabel = 0;
            int melhorCount = -1;
            for (int l = 0; l < K; l++) {
                if (contagemGrupoLabel[g][l] > melhorCount) {
                    melhorCount = contagemGrupoLabel[g][l];
                    melhorLabel = l;
                }
            }
            mapaGrupoParaLabel[g] = melhorLabel;
        }

        // Matriz de confusão: linhas = verdade, colunas = previsto
        int[][] conf = new int[K][K];
        int corretos = 0;
        for (Amostra a : amostras) {
            int previsto = mapaGrupoParaLabel[a.grupo];
            int verdade = a.label;
            if (verdade >= 0 && verdade < K) {
                conf[verdade][previsto]++;
                if (verdade == previsto) corretos++;
            }
        }
        double acuracia = 100.0 * corretos / amostras.length;

        System.out.println("Resultado do agrupamento (amostra: grupo -> labelPrevisto | labelVerdadeiro):");
        for (int i = 0; i < amostras.length; i++) {
            Amostra a = amostras[i];
            int previsto = mapaGrupoParaLabel[a.grupo];
            System.out.printf(Locale.US, "#%03d: g%d -> %d | %d\n", i, a.grupo, previsto, a.label);
        }

        System.out.println("\nMatriz de confusão (linhas=verdade, colunas=previsto):");
        for (int i = 0; i < K; i++) {
            for (int j = 0; j < K; j++) {
                System.out.print(conf[i][j] + (j == K - 1 ? "" : " "));
            }
            System.out.println();
        }
        System.out.printf(Locale.US, "\nAcurácia (após mapear clusters para labels por maioria): %.2f%%\n", acuracia);
    }

    public static double calcularDistanciaEuclidiana(Amostra a1, Amostra a2) {
        double somaDasDiferencasAoQuadrado = 0.0;
        for (int i = 0; i < a1.input.length; i++) {
            double diferenca = a1.input[i] - a2.input[i];
            somaDasDiferencasAoQuadrado += (diferenca * diferenca);
        }
        return Math.sqrt(somaDasDiferencasAoQuadrado);
    }

}