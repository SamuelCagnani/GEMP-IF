package Intefaces;

import Enums.MutationType;

/**
 * Interface de abstração para indivíduos de uma população em algoritmos genéticos.
 * 
 * <p>Esta interface define os métodos essenciais que qualquer indivíduo deve
 * implementar para ser utilizado em um algoritmo genético genérico. Permite
 * a criação de diferentes tipos de representações (binária, real, permutação, etc.)
 * mantendo a mesma estrutura do algoritmo.</p>
 *
 * @author Luís Ferreira
 * @version 1.0
 * @since 2025
 */
public interface Individuo {

    /**
     * Calcula a medida de qualidade da solução representada por este indivíduo.
     *
     *
     * @return valor inteiro representando a qualidade da solução
     */
    double fitness();

    /**
     * Gera valores aleatórios para os genes deste indivíduo.
     * 
     * <p>Este método é usado na inicialização da população para criar
     * indivíduos com características aleatórias.</p>
     */
    void gerarRandom();

    /**
     * Realiza o cruzamento (crossover) entre este indivíduo e outro.
     * 
     * <p>O crossover é uma operação genética que combina características
     * de dois pais para gerar um novo indivíduo (filho).</p>
     *
     * @param outro o outro indivíduo pai para o cruzamento
     * @return novo indivíduo resultante do cruzamento
     */
    Individuo crossover(Individuo outro);

    /**
     * Aplica mutação nos genes deste indivíduo.
     * 
     * <p> A mutação introduz uma mudança nos genes do indivíduo de forma
     * aleatória, ou seja, nem sempre aproxima o indivíduo da melhor reposta
     * </p>
     *
     * @param mType Enumerado de decisão para qual tipo de mutação aplicar
     */
    void mutate(MutationType mType);

    /**
     * Cria uma cópia exata deste indivíduo.
     *
     * @return clone do indivíduo atual
     */
    Individuo clone();

    String toString();
}
