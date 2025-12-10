package AlgoritmoGenetico;

/**
 * Classe para armazenar estatísticas de uma geração do algoritmo genético.
 * 
 * <p>Mantém informações sobre o desempenho da população em uma geração específica,
 * incluindo fitness máximo, mínimo, médio e tempo de execução.</p>
 * 
 * @author Luís Ferreira
 * @version 1.0
 * @since 2025
 */
public class EstatisticaGeracao {
    
    /** Número da geração */
    private int geracao;
    
    /** Melhor fitness encontrado na geração */
    private double melhorFitness;
    
    /** Pior fitness encontrado na geração */
    private double piorFitness;
    
    /** Fitness médio da população na geração */
    private double mediaFitness;
    
    /** Tempo de execução acumulado até esta geração (em milissegundos) */
    private long tempoExecucao;

    /**
     * Construtor para criar estatísticas de uma geração.
     * 
     * @param geracao número da geração
     * @param melhor melhor fitness da geração
     * @param pior pior fitness da geração
     * @param media fitness médio da geração
     */
    public EstatisticaGeracao(int geracao, double melhor, double pior, double media) {
        this.geracao = geracao;
        this.melhorFitness = melhor;
        this.piorFitness = pior;
        this.mediaFitness = media;
    }

    /**
     * Retorna o número da geração.
     * 
     * @return número da geração
     */
    public int getGeracao() {
        return geracao;
    }

    /**
     * Define o número da geração.
     * 
     * @param geracao número da geração
     */
    public void setGeracao(int geracao) {
        this.geracao = geracao;
    }

    /**
     * Retorna o melhor fitness da geração.
     * 
     * @return melhor fitness
     */
    public double getMelhorFitness() {
        return melhorFitness;
    }

    /**
     * Define o melhor fitness da geração.
     * 
     * @param melhorFitness melhor fitness
     */
    public void setMelhorFitness(int melhorFitness) {
        this.melhorFitness = melhorFitness;
    }

    /**
     * Retorna o pior fitness da geração.
     * 
     * @return pior fitness
     */
    public double getPiorFitness() {
        return piorFitness;
    }

    /**
     * Define o pior fitness da geração.
     * 
     * @param piorFitness pior fitness
     */
    public void setPiorFitness(int piorFitness) {
        this.piorFitness = piorFitness;
    }

    /**
     * Retorna o fitness médio da geração.
     * 
     * @return fitness médio
     */
    public double getMediaFitness() {
        return mediaFitness;
    }

    /**
     * Define o fitness médio da geração.
     * 
     * @param mediaFitness fitness médio
     */
    public void setMediaFitness(double mediaFitness) {
        this.mediaFitness = mediaFitness;
    }

    /**
     * Retorna o tempo de execução acumulado.
     * 
     * @return tempo em milissegundos
     */
    public long getTempoExecucao() {
        return tempoExecucao;
    }

    /**
     * Define o tempo de execução acumulado.
     * 
     * @param tempoExecucao tempo em milissegundos
     */
    public void setTempoExecucao(long tempoExecucao) {
        this.tempoExecucao = tempoExecucao;
    }
}
