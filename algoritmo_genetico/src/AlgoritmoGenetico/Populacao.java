package AlgoritmoGenetico;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import Enums.MutationType;
import Intefaces.Individuo;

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
        populacao.sort((a,b) -> Double.compare(b.fitness(), a.fitness()));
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

            T filho = (T) pai1.crossover(pai2);
            filho.mutate(MutationType.SWAP);
            novaPopulacao.add(filho);
        }
        populacao = novaPopulacao;
    }

    /**
     * Retorna o melhor indivíduo da população.
     * Se todos são inválidos, gera um novo aleatório.
     *
     * @return indivíduo com maior fitness
     */
    public T getMelhor() {
        T melhor = populacao.getFirst();
        // Se o melhor tem fitness muito baixo (caminho inválido), gerar um novo
        if (melhor.fitness() < 0.001) {
            // Tentar encontrar um válido na população
            for (T individuo : populacao) {
                if (individuo.fitness() > 0.001) {
                    return individuo;
                }
            }
            // Se não encontrou nenhum válido, o primeiro já serve (será corrigido no getDistanciaTotal)
        }
        return melhor;
    }

    /**
     * Imprime o fitness de todos os indivíduos da população.
     */
    public void printPopulacao() {
       for (T t : populacao) {
           System.out.println("Fitness: " + t.fitness());
       }
    }

    public EstatisticaGeracao calcularEstatisticas(int geracao) {
        double melhor = populacao.getFirst().fitness();
        double pior = populacao.getLast().fitness();
        double media = populacao.stream().mapToDouble(Individuo::fitness).average().orElse(0);

        return new EstatisticaGeracao(geracao, melhor, pior, media);
    }

    public boolean convergiu(List<EstatisticaGeracao> historico, int geracoesSemMelhora) {
        if (historico.size() < geracoesSemMelhora) return false;

        double melhorAtual = historico.getLast().getMelhorFitness();
        double melhorAnterior = historico.get(historico.size() - geracoesSemMelhora).getMelhorFitness();

        return melhorAnterior == melhorAtual;
    }

}
