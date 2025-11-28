/**
 * Configurações centralizadas do Algoritmo Genético.
 * 
 * <p>Esta classe contém todas as constantes e parâmetros configuráveis
 * utilizados pelo algoritmo genético, permitindo fácil ajuste dos
 * parâmetros sem modificar o código principal.</p>
 * 
 * @author Luís Ferreira
 * @version 1.0
 * @since 2025
 */
public class AlgoritmoGeneticoConfig {
    
    /** Número de indivíduos na população */
    public static final int TAMANHO_POPULACAO = 10;
    
    /** Número máximo de gerações a serem executadas */
    public static final int MAX_GERACOES = 100;
    
    /** Valor alvo de fitness para parar a execução */
    public static final int TARGET_FITNESS = 961;
    
    /** Quantidade de indivíduos selecionados para reprodução */
    public static final int QUANTIDADE_SELECAO = 5;
    
    /** Número de melhores indivíduos preservados (elitismo) */
    public static final int ELITISMO = 2;
    
    /** Taxa de mutação aplicada aos cromossomos (0.0 a 1.0) */
    public static final double TAXA_MUTACAO = 0.1;
    
    /** Tamanho do cromossomo binário de cada indivíduo */
    public static final int TAMANHO_CROMOSSOMO = 5;
    
    /** Habilita saída detalhada durante a execução */
    public static final boolean VERBOSE = true;
    
    /** Intervalo de gerações para exibir estatísticas */
    public static final int INTERVALO_LOG = 10;
}
