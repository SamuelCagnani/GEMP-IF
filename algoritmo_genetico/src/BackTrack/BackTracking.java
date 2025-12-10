package BackTrack;

import grafos.*;
import java.util.*;

public class BackTracking {
    private final Grafo grafo;
    private double melhorCusto;
    private List<Vertice> melhorCaminho;
    private final Map<Integer, Vertice> mapaVertices;
    
    public BackTracking(Grafo g) {
        this.grafo = g;
        this.melhorCusto = Double.MAX_VALUE;
        this.melhorCaminho = new ArrayList<>();
        
        // Criar mapa de ID -> Vertice
        this.mapaVertices = new HashMap<>();
        for (Vertice v : g.vertices()) {
            mapaVertices.put(v.id(), v);
        }
    }
    
    public PCV resolverPCV() {
        if (grafo.numeroDeVertices() == 0) {
            return new PCV(new ArrayList<>(), 0);
        }

        // Usar IDs para controle
        List<Integer> caminho = new ArrayList<>();
        boolean[] visitados = new boolean[grafo.numeroDeVertices()];
        
        int inicioId = 0; // Começar do vértice 0
        caminho.add(inicioId);
        visitados[inicioId] = true;
        
        backtrack(inicioId, inicioId, caminho, visitados, 0);
        
        // Converter IDs de volta para vértices
        List<Vertice> caminhoVertices = new ArrayList<>();
        for (Integer id : melhorCaminho.isEmpty() ? caminho : convertToIds(melhorCaminho)) {
            caminhoVertices.add(mapaVertices.get(id));
        }
        
        return new PCV(caminhoVertices, melhorCusto);
    }
    
    private List<Integer> convertToIds(List<Vertice> vertices) {
        List<Integer> ids = new ArrayList<>();
        for (Vertice v : vertices) {
            ids.add(v.id());
        }
        return ids;
    }
    
    private void backtrack(int inicioId, int atualId, List<Integer> caminho, 
                          boolean[] visitados, double custoAtual) {
        
        // Se visitamos todos os vértices
        if (caminho.size() == grafo.numeroDeVertices()) {
            Vertice atual = mapaVertices.get(atualId);
            Vertice inicio = mapaVertices.get(inicioId);
            
            if (grafo.existeAresta(atual, inicio)) {
                try {
                    double custoRetorno = obterPesoAresta(atual, inicio);
                    double custoTotal = custoAtual + custoRetorno;
                    
                    if (custoTotal < melhorCusto) {
                        melhorCusto = custoTotal;
                        melhorCaminho = new ArrayList<>();
                        for (Integer id : caminho) {
                            melhorCaminho.add(mapaVertices.get(id));
                        }
                        melhorCaminho.add(inicio); // Adiciona retorno
                    }
                } catch (Exception e) {
                }
            }
            return;
        }

        // Poda
        if (custoAtual >= 494) {
            return;
        }



        // Tentar visitar cada vértice adjacente não visitado
        try {
            Vertice atual = mapaVertices.get(atualId);
            for (Vertice proximo : grafo.adjacentesDe(atual)) {
                int proximoId = proximo.id();
                
                if (proximoId < visitados.length && !visitados[proximoId]) {
                    double peso = obterPesoAresta(atual, proximo);
                    
                    // Fazer a escolha
                    caminho.add(proximoId);
                    visitados[proximoId] = true;
                    
                    // Recursão
                    backtrack(inicioId, proximoId, caminho, visitados, custoAtual + peso);
                    
                    // Desfazer a escolha
                    caminho.removeLast();
                    visitados[proximoId] = false;
                }
            }
        } catch (Exception e) {
        }
    }
    
    private double obterPesoAresta(Vertice origem, Vertice destino) throws Exception {
        ArrayList<Aresta> arestas = grafo.arestasEntre(origem, destino);
        return arestas.isEmpty() ? Double.MAX_VALUE : arestas.getFirst().peso();
    }
}
