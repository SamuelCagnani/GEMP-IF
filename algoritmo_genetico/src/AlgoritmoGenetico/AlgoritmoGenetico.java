package AlgoritmoGenetico;

import Intefaces.Individuo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class AlgoritmoGenetico<T extends Individuo> {

    private int generation;
    private final int maxGeneration;
    private int targetFitness;

    private Populacao<T> p;


    public AlgoritmoGenetico(Supplier<T> factory, int sizePopulation) {
        p = new Populacao<T>(sizePopulation);
        p.initialize(factory);
        this.maxGeneration = 100;
        this.generation = 0;
        this.targetFitness = 0;
    }

    public AlgoritmoGenetico(Supplier<T> factory, int sizePopulation, int maxGeneration) {
        Populacao<T> p = new Populacao<T>(sizePopulation);
        p.initialize(factory);
        this.maxGeneration = maxGeneration;
        this.generation = 0;
    }

    public T InitCycleOfLife() {
         List<EstatisticaGeracao> historico = new ArrayList<>();
        do  {
            generation++;
           List<T> l = p.select(6);
            p.recombine(l);
            p.evaluate();

            T melhor = p.getMelhor();
            EstatisticaGeracao stats = p.calcularEstatisticas(generation);

            // deixei rodar todas as gerações
            // if (melhor.fitness() >= 0.99) {
            //     System.out.println("Solução encontrada na geração: " + generation);
            //     imprimirRelatorioFinal(historico, p);
            //     break;
            // }

            // Comentado para saída limpa
            // if (generation % 10 == 0 || AlgoritmoGeneticoConfig.VERBOSE) {
            //     System.out.printf("Gen %d: Melhor=%.3f, Pior=%.3f, Média=%.1f\n",
            //             generation, stats.getMelhorFitness(),
            //             stats.getPiorFitness(), stats.getMediaFitness());
            // }

            if (p.convergiu(historico, 20)) {
                System.out.println("Algoritmo Convergiu!");
                break;
            }

        }while(generation < maxGeneration);

        return p.getMelhor();
    }


    public void imprimirRelatorioFinal(List<EstatisticaGeracao> historico, Populacao<T> p) {
        System.out.println("\n ---- Relatório Final ----");
        System.out.println("Gerações executadas: " + historico.size());
        System.out.println("Melhor fitness alcançado: " + p.getMelhor().fitness());
    }

}
