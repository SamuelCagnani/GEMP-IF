import java.util.List;


public class Main {
    public static void main(String[] args) {
        Populacao<Binario> p = new Populacao<>(10);
        p.initialize(Binario::new);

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
            if (melhor.fitness() >= targetFitness) {
                System.out.println("Solução encontrada na geração " + geracao);
                break;
            }


        }while(geracao < maxGeracao);

    }
}