import java.util.ArrayList;
import java.util.List;

/**
 * Classe principal que executa o algoritmo genético para otimização de números binários.
 * 
 * <p>Este programa implementa um algoritmo genético que busca encontrar um número binário
 * cujo quadrado seja próximo ao valor alvo (961). O algoritmo utiliza operações de
 * seleção, crossover e mutação para evoluir uma população de indivíduos binários.</p>
 * 
 * <p>O algoritmo para quando:</p>
 * <ul>
 *   <li>Encontra uma solução com fitness >= 961</li>
 *   <li>Atinge o número máximo de gerações (100)</li>
 *   <li>A população converge (sem melhoria por 20 gerações)</li>
 * </ul>
 * 
 * @author Luís Ferreira
 * @version 1.0
 * @since 2025
 */
public class Main {
    /**
     * Método principal que executa o algoritmo genético.
     * 
     * <p>Inicializa uma população de 20 indivíduos binários e executa o algoritmo
     * genético por até 100 gerações ou até encontrar uma solução ótima.</p>
     * 
     * @param args argumentos da linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        Populacao<Binario> p = new Populacao<>(20);
        p.initialize(Binario::new);
        List<EstatisticaGeracao> historico = new ArrayList<>();
        long inicioTempo = System.currentTimeMillis();

        int geracao = 0;
        int maxGeracao = 100;
        int targetFitness = 961;

        System.out.println("Geração inicial: ");
        p.evaluate();
        p.printPopulacao();

        do {
            geracao++;
            List<Binario> l = p.select(5);
            p.recombine(l);
            p.evaluate();

            System.out.println("Geração " + geracao + ":");
            p.printPopulacao();

            Binario melhor = p.getMelhor();

            long tempoGeracao = System.currentTimeMillis() - inicioTempo;
            EstatisticaGeracao stats = p.calcularEstatisticas(geracao);
            stats.setTempoExecucao(tempoGeracao);
            historico.add(stats);

            if (melhor.fitness() >= targetFitness) {
                System.out.println("Solução encontrada na geração: " + geracao);
                imprimirRelatorioFinal(historico, p);
                break;
            }

            if (geracao % 10 == 0 || AlgoritmoGeneticoConfig.VERBOSE) {
                System.out.printf("Gen %d: Melhor=%d, Pior=%d, Média=%.1f\n",
                                    geracao, stats.getMelhorFitness(),
                                    stats.getPiorFitness(), stats.getMediaFitness());
            }

            if (p.convergiu(historico, 20)) {
                System.out.println("Algoritmo Convergiu!");
                break;
            }


        }while(geracao < maxGeracao);

        imprimirRelatorioFinal(historico, p);
    }

    /**
     * Imprime um relatório final com as estatísticas da execução do algoritmo genético.
     * 
     * @param historico lista com as estatísticas de cada geração executada
     * @param p população final após a execução do algoritmo
     */
    public static void imprimirRelatorioFinal(List<EstatisticaGeracao> historico, Populacao<Binario> p) {
        System.out.println("\n ======= Relatório Final ====== ");
        System.out.println("Geração executadas: " + historico.size());
        System.out.println("Melhor fitness alcançado: " + historico.getLast().getMelhorFitness());
        System.out.println("Tempo total: " + historico.getLast().getTempoExecucao());
        System.out.println("Convergência: " + (p.convergiu(historico, 20) ? "Sim" : "Não"));
    }
}