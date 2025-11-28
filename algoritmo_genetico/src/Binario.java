
import java.util.Random;
import java.util.Vector;

public class Binario implements Individuo {

    private final Random r = new Random();
    private static final int MAX_DIGIT = 5;
    private static final double TAXA_MUTACAO = 0.1;

    private Vector<Integer> vBin;
    private int value;

    public Binario() {
        vBin = new Vector<>();
        gerarRandom();
    }

    @Override
    public int fitness() {
        return value*value;
    }

    @Override
    public void gerarRandom() {
        vBin.clear();
        for (int i = 0; i < MAX_DIGIT; i++) {
            vBin.add(r.nextInt(2));
        }
       value = binToInt(vBin);
    }

    private int binToInt(Vector<Integer> vBin) {
        int potencia = 0;
        int valor = 0;
        for (int i = MAX_DIGIT-1; i >= 0; i--) {
            if (vBin.get(i) == 1) {
                valor += (int) Math.pow(2, potencia);
            }
            potencia++;
        }
        return valor;
    }

    @Override
    public Individuo crossover(Individuo outro) {
        Binario novoBin = new Binario();
        novoBin.vBin.clear();

        int corte = r.nextInt(MAX_DIGIT);

        for (int i = 0; i < MAX_DIGIT; i++) {
            if (i < corte) {
                novoBin.vBin.add(((Binario) outro).vBin.get(i));
            }
            else {
                novoBin.vBin.add(this.vBin.get(i));
            }
        }

        novoBin.value = novoBin.binToInt(novoBin.vBin);
        return novoBin;
    }

    @Override
    public void mutate() {
        for (int i = 0; i < MAX_DIGIT; i++) {
            if (r.nextDouble() < TAXA_MUTACAO) {
                vBin.set(i, vBin.get(i) == 0 ? 1 : 0);
            }
        }
        value = binToInt(vBin);
    }

    @Override
    public Individuo clone() {
        Binario copia = new Binario();
        copia.vBin = new Vector<>(this.vBin);
        copia.value = this.value;
        return copia;
    }

    public String getStringBinaria() {
        StringBuilder strBin = new StringBuilder();
        for (Integer i : vBin) {
            strBin.append(i);
        }
        return strBin.toString();
    }

    public int getValue() {
        return value;
    }
}
