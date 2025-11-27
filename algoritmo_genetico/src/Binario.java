import java.util.Random;

public class Binario {

    private static final int LIMIT_BIN = 5;
    private static final Random r = new Random();

    private String strBin;

    public Binario(String strbin) {
        if (!isValidString(strbin)) {
            System.out.println("Erro: string binária inválida");
            System.exit(1);
        }

        this.strBin = strbin;
    }

    public Binario() {
        gerarRandom();
    }

    public int binToInt() {
        if (strBin == null || strBin.length() != LIMIT_BIN) {
            System.err.println("Erro: binário inválido ao converter");
            System.exit(1);
        }

        return Integer.parseInt(strBin, 2);
    }

    public void setStrBin(int index, char bin) {
       StringBuilder sb = new StringBuilder(strBin);
       sb.setCharAt(index, bin);
       strBin = sb.toString();
    }

    public void gerarRandom() {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < LIMIT_BIN; i++) {
            char bit = (char) ('0' + r.nextInt(2));
            sb.append(bit);
        }

        this.strBin = sb.toString();
    }

    public void setStrBin(String strBin) {
        if (!isValidString(strBin))
            return;

        this.strBin = strBin;
    }

    public String getStringBin() {
        return strBin;
    }

    private boolean isValidString(String s) {
        if (s.isBlank() || s.length() > 5) {
            return false;
        }

       for (int i = 0; i < s.length(); i++) {
           if (s.charAt(i) != '0' && s.charAt(i)!= '1')
                return false;
       }

       return true;
    }

    public int fitness() {
        int decimal = binToInt();
        return decimal * decimal;
    }


}
