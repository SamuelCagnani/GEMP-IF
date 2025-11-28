public interface Individuo {

    int fitness();

    void gerarRandom();

    Individuo crossover(Individuo outro);

    void mutate();

    Individuo clone();
}
