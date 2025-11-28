import java.util.*;
import java.util.function.Supplier;

/**
 * Classe genérica para representar uma população em algoritmos genéticos.
 * 
 * <p>Esta classe encapsula uma coleção de indivíduos e implementa as operações
 * fundamentais de um algoritmo genético: inicialização, avaliação, seleção,
 * recombinação e cálculo de estatísticas.</p>
 * 
 * @param <T> tipo do indivíduo que deve implementar a interface Individuo
 * @author Luís Ferreira
 * @version 1.0
 * @since 2025
 */
public class Populacao<T extends Individuo> {

    /** Lista contendo todos os indivíduos da população */
    private List<T> populacao;
    
    /** Tamanho fixo da população */
    private int tamanho;

    /** Gerador de números aleatórios para operações genéticas */
    private final Random r = new Random();

    /**
     * Construtor que define o tamanho da população.
     * 
     * @param tamanho número de indivíduos na população
     */
    public Populacao(int tamanho) {
        this.tamanho = tamanho;
        this.populacao = new ArrayList<>(tamanho);
    }

    /**
     * Inicializa a população com indivíduos criados pela factory fornecida.
     * 
     * @param factory função que cria novos indivíduos
     */
    public void initialize(Supplier<T> factory) {
        for (int i = 0; i < tamanho; i++) {
            populacao.add(factory.get());
        }
    }

    /**
     * Avalia todos os indivíduos e ordena a população por fitness (decrescente).
     */
    public void evaluate() {
        populacao.sort((a,b) -> Integer.compare(b.fitness(), a.fitness()));
    }

    /**
     * Seleciona os melhores indivíduos da população.
     * 
     * @param quantidade número de indivíduos a serem selecionados
     * @return lista com os melhores indivíduos
     */
    public List<T> select(int quantidade) {
        return new ArrayList<>(populacao.subList(0, Math.min(quantidade, populacao.size())));
    }

    /**
     * Gera uma nova população através de recombinação e mutação.
     * 
     * <p>Mantém os melhores indivíduos (elitismo) e preenche o restante
     * da população com filhos gerados por crossover e mutação.</p>
     * 
     * @param list lista de indivíduos selecionados para reprodução
     */
    public void recombine(List<T> list) {
        List<T> novaPopulacao = new ArrayList<>();
        novaPopulacao.addAll(list.subList(0, Math.min(2, list.size())));

        while (novaPopulacao.size() < tamanho) {
            T pai1 = list.get(r.nextInt(list.size()));
            T pai2 = list.get(r.nextInt(list.size()));

            @SuppressWarnings("unchecked")
            T filho = (T) pai1.crossover(pai2);
            filho.mutate();
            novaPopulacao.add(filho);
        }
        populacao = novaPopulacao;
    }

    /**
     * Retorna o melhor indivíduo da população.
     * 
     * @return indivíduo com maior fitness
     */
    public T getMelhor() {
        return populacao.getFirst();
    }

    /**
     * Imprime o fitness de todos os indivíduos da população.
     */
    public void printPopulacao() {
       for (T t : populacao) {
           System.out.println("Fitness: " + t.fitness());
       }
    }

    /**
     * Calcula estatísticas da população atual.
     * 
     * @param geracao número da geração atual
     * @return objeto com estatísticas da geração
     */
    public EstatisticaGeracao calcularEstatisticas(int geracao) {
        int melhor = populacao.getFirst().fitness();
        int pior = populacao.getLast().fitness();
        double media = populacao.stream().mapToInt(Individuo::fitness).average().orElse(0);

        return new EstatisticaGeracao(geracao, melhor, pior, media);
    }

    /**
     * Verifica se a população convergiu (sem melhoria por várias gerações).
     * 
     * @param historico lista com estatísticas das gerações anteriores
     * @param geracoesSemMelhora número de gerações sem melhoria para considerar convergência
     * @return true se a população convergiu, false caso contrário
     */
    public boolean convergiu(List<EstatisticaGeracao> historico, int geracoesSemMelhora) {
        if (historico.size() < geracoesSemMelhora) return false;

        int melhorAtual = historico.getLast().getMelhorFitness();
        int melhorAnterior = historico.get(historico.size() - geracoesSemMelhora).getMelhorFitness();

        return melhorAnterior == melhorAtual;
    }
}
