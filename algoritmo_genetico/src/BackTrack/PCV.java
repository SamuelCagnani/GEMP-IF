package BackTrack;

import grafos.Vertice;

import java.util.List;

public record PCV(List<Vertice> caminho, double custo) {

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Caminho: ");
        for (int i = 0; i < caminho.size(); i++) {
            sb.append(caminho.get(i).id());
            if (i < caminho.size() - 1) sb.append(" -> ");
        }
        sb.append("\nCusto total: ").append(custo);
        return sb.toString();
    }

    public double getCustoTotal() {
        return custo;
    }
    
    public String getCaminho() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < caminho.size(); i++) {
            sb.append(caminho.get(i).id());
            if (i < caminho.size() - 1) {
                sb.append(" - ");
            }
        }
        return sb.toString();
    }
}
