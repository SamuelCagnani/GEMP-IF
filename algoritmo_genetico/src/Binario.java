/**
 * Representa um indivíduo binário no algoritmo genético.
 * 
 * <p>Cada indivíduo possui um cromossomo binário de tamanho fixo e implementa
 * operações genéticas como crossover e mutação. O fitness é calculado como
 * o quadrado do valor decimal representado pelo cromossomo binário.</p>
 * 
 * <p>Exemplo: cromossomo [1,1,1,1,1] representa o valor 31, com fitness 961.</p>
 *
 * @author Luís Ferreira
 * @version 1.0
 * @since 2025
 */


import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Binario implements Individuo {

    /** Gerador de números aleatórios para operações genéticas */
    private final Random random = new Random();

    /** Lista representando o cromossomo binário */
    private List<Integer> cromossomos;

    /** Valor decimal do cromossomo binário */
    private int valor;
    
    /** Cache do valor de fitness calculado */
    private int fitnessCached;

    /** Flag indicando se o valor decimal foi calculado */
    private boolean valorCalculado = false;
    
    /** Flag indicando se o fitness foi calculado */
    private boolean fitnessCalculado = false;

    /**
     * Construtor padrão que cria um indivíduo com cromossomo aleatório.
     */
    public Binario() {
        cromossomos = new ArrayList<>(AlgoritmoGeneticoConfig.TAMANHO_CROMOSSOMO);
        gerarRandom();
    }

    /**
     * Construtor que cria um indivíduo com cromossomo específico.
     * 
     * @param cromossomos lista de inteiros (0 ou 1) representando o cromossomo
     */
    public Binario(List<Integer> cromossomos) {
        this.cromossomos = new ArrayList<>(cromossomos);
        this.valorCalculado = false;
    }

    @Override
    public int fitness() {
       if (!valorCalculado) {
           calcularValor();
       }
        if (!fitnessCalculado) {
            fitnessCached = valor * valor;
            fitnessCalculado = true;
        }
       return fitnessCached;
    }

    @Override
    public void gerarRandom() {
        fitnessCalculado = false;
        cromossomos.clear();
        for (int i = 0; i < AlgoritmoGeneticoConfig.TAMANHO_CROMOSSOMO; i++) {
            cromossomos.add(random.nextInt(2));
        }
       valorCalculado = false;
    }

    /**
     * Calcula o valor decimal do cromossomo binário e armazena em cache.
     */
    private void calcularValor() {
        valor = 0;
        for (int i = 0; i < cromossomos.size(); i++) {
            if (cromossomos.get(i) == 1) {
                valor |= (1 << (cromossomos.size() - 1 - i));
            }
        }
        valorCalculado = true;
    }

    @Override
    public Individuo crossover(Individuo outro) {
        if (!(outro instanceof Binario outroBinario)) {
            throw new IllegalArgumentException("Crossover deve ser entre indivíduos do mesmo tipo");
        }

        List<Integer> novoCromossomo = new ArrayList<>(AlgoritmoGeneticoConfig.TAMANHO_CROMOSSOMO);
        int pontoCorte = random.nextInt(AlgoritmoGeneticoConfig.TAMANHO_CROMOSSOMO);

        for (int i = 0; i < AlgoritmoGeneticoConfig.TAMANHO_CROMOSSOMO; i++) {
            if (i < pontoCorte) {
                novoCromossomo.add(outroBinario.cromossomos.get(i));
            }
            else {
                novoCromossomo.add(this.cromossomos.get(i));
            }
        }
        return new Binario(novoCromossomo);
    }

    @Override
    public void mutate() {
        fitnessCalculado = false;
        for (int i = 0; i < cromossomos.size(); i++) {
            if (random.nextDouble() < AlgoritmoGeneticoConfig.TAXA_MUTACAO) {
                cromossomos.set(i, cromossomos.get(i) == 0 ? 1 : 0);
                valorCalculado = false;
            }
        }
    }

    @Override
    public Individuo clone() {
        Binario copia = new Binario(this.cromossomos);
        copia.valor = this.valor;
        copia.valorCalculado = this.valorCalculado;
        copia.fitnessCalculado = this.fitnessCalculado;
        copia.fitnessCached = this.fitnessCached;
        return copia;
    }

    /**
     * Retorna a representação binária do cromossomo como string.
     * 
     * @return string contendo a sequência de 0s e 1s
     */
    public String getRepresentacaoBinaria() {
        StringBuilder strBin = new StringBuilder(cromossomos.size());
        cromossomos.forEach(strBin::append);
        return strBin.toString();
    }

    /**
     * Retorna o valor decimal representado pelo cromossomo binário.
     * 
     * @return valor decimal do cromossomo
     */
    public int getValor() {
        if (!valorCalculado) {
            calcularValor();
        }
        return valor;
    }

    /**
     * Retorna uma representação textual completa do indivíduo.
     * 
     * @return string formatada com representação binária, valor decimal e fitness
     */
    public String toString() {
        return String.format("Binário: %s | Valor: %d | Fitness: %d",
                            getRepresentacaoBinaria(), getValor(), fitness());
    }
}
