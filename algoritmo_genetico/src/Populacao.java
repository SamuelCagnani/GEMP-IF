import java.util.*;
import java.util.List;
import java.util.Random;

public class Populacao {

    private List<Binario> populacao;
    private final int MAX_POPULATION;
    private final Random r = new Random();


    public Populacao(int MAX_POPULATION) {
        this.MAX_POPULATION = MAX_POPULATION;
        populacao = new ArrayList<>(MAX_POPULATION);
    }

    public void initialize() {

        for (int i = 0; i < MAX_POPULATION; i++) {

            populacao.add(new Binario());
        }

    }


    public Vector<Binario> evaluateAndSelect() {
       Vector<Binario> v_bestFive = new Vector<>();
       populacao.sort(((o1, o2) -> Integer.compare(o2.fitness(), o1.fitness())));


       System.out.println("Melhores: ");
       for (int i = 0; i < 5; i++) {
           v_bestFive.add(populacao.get(i));
           System.out.println(populacao.get(i).getStringBin() + ": " + populacao.get(i).binToInt());
       }
       System.out.println("---------------------------");
       return v_bestFive;
    }

    public void recombinar(Vector<Binario> v_bestFive) {
        /**
         * TODO:
         *  1- Gerar um número aleatório do index que vai pegar de cada BIN
         *  2 - Formar outros 5 indivíduos
         *  3- Salvar na lista de BIN
         *
         *  OPICIONAL
         *      1- Definir uma constante para o 5
         *
         */

        populacao.clear();
        populacao.addAll(v_bestFive);


         String novosIndividuos = "";


        for (int i = 0; i < 5; i++) {

            StringBuilder sb = new StringBuilder();

            for (int j = 0; j < 5; j++) {

                Binario b = v_bestFive.get(j);
                int index = r.nextInt(5);
                sb.append(b.getStringBin().charAt(index));
            }
            novosIndividuos = sb.toString();
            System.out.println("Formado: " + novosIndividuos);
            novosIndividuos = mutate(novosIndividuos);
            System.out.println("Mudado: " + novosIndividuos);
            populacao.add(new Binario(novosIndividuos));
        }

    }

    private String mutate(String s) {

        int index = r.nextInt(5);
        int index2 = r.nextInt(5);

        StringBuilder sb = new StringBuilder();

       sb.append(s);
       sb.setCharAt(index2, s.charAt(index));
       sb.setCharAt(index, s.charAt(index2));
       return sb.toString();

    }

    public void getPopulacao() {
        for (Binario b : populacao) {
            System.out.println(b.getStringBin() + ": " + b.binToInt());
        }
    }
}
