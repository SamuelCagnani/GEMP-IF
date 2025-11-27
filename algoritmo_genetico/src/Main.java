import java.util.Vector;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        Populacao p = new Populacao(10);
        p.initialize();
        p.getPopulacao();
        System.out.println("----------------");
        Vector<Binario> v = p.evaluateAndSelect();

        int count = 0;
        do {
            p.recombinar(v);
            p.getPopulacao();
            v = p.evaluateAndSelect();
            count++;
        }while (count != 10);
    }
}