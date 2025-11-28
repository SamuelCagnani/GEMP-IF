
import java.util.*;
import java.util.function.Supplier;

/**
 * Classe com objeto genérico para abstração de uma população em Java
 * @param <T> Objeto que implementa a interface indivíduo
 */
@SuppressWarnings("unchecked")
public class Populacao<T extends Individuo> {

    private List<T> populacao;
    private int tamanho;

    private final Random r = new Random();


    public Populacao(int tamanho) {
        this.tamanho = tamanho;
        this.populacao = new ArrayList<>(tamanho);
    }

    public void initialize(Supplier<T> factory) {
        for (int i = 0; i < tamanho; i++) {
            populacao.add(factory.get());
        }
    }

    public void evaluate() {
        populacao.sort((a,b) -> Integer.compare(b.fitness(), a.fitness()));
    }

    public List<T> select(int quantidade) {
        return new ArrayList<>(populacao.subList(0, Math.min(quantidade, populacao.size())));
    }

    public void recombine(List<T> list) {
        List<T> novaPopulacao = new ArrayList<>();
        novaPopulacao.addAll(list.subList(0, Math.min(2, list.size())));

        while (novaPopulacao.size() < tamanho) {
            T pai1 = list.get(r.nextInt(list.size()));
            T pai2 = list.get(r.nextInt(list.size()));

            T filho = (T) pai1.crossover(pai2);
            filho.mutate();
            novaPopulacao.add(filho);
        }
        populacao = novaPopulacao;
    }

    public T getMelhor() {
        return populacao.getFirst();
    }


    public void printPopulacao() {
       for (T t : populacao) {
           System.out.println("Fitness: " + t.fitness());
       }
    }
}
