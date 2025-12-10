package Impl;

import grafos.Aresta;
import grafos.Grafo;
import grafos.Vertice;

import java.util.ArrayList;

public class GrafoListaAdjacencia implements Grafo {

    private int nVertices;
    private ArrayList<ArrayList<Aresta>> adj;

    public GrafoListaAdjacencia(int n) {
        this.nVertices = n;
        adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
    }

    @Override
    public void adicionarAresta(Vertice origem, Vertice destino) throws Exception {
        adicionarAresta(origem, destino, 1.0);
    }

    @Override
    public void adicionarAresta(Vertice origem, Vertice destino, double peso) throws Exception {
        Aresta a = new Aresta(origem, destino, peso);
        if (!adj.get(origem.id()).add(a)) {
            throw new Exception("Não foi possível adicionar a aresta!");
        }
    }

    @Override
    public boolean existeAresta(Vertice origem, Vertice destino) {
        for (Aresta a : adj.get(origem.id())) {
            if (a.destino().id() == destino.id())
                return true;
        }
        return false;
    }

    @Override
    public int grauDoVertice(Vertice vertice) throws Exception {
        if (vertice.id() < 0 || vertice.id() >= nVertices)
           throw new Exception("Vértice inválido!");

        // Pegar o tamanho da sub lista vertice.id()
        // Olhar para todas as outras listas procurando se destino é igual a vertice.id
        int grau = 0;

        for (ArrayList<Aresta> arestas : adj) {
            for (Aresta a : arestas) {
                if (a.destino().id() == vertice.id())
                    grau++;
            }
        }
        return grau + adj.get(vertice.id()).size();
    }

    @Override
    public int numeroDeVertices() {
        return nVertices;
    }

    @Override
    public int numeroDeArestas() {
        int total = 0;
        for (var lista: adj) total += lista.size();
        return total;
    }

    @Override
    public ArrayList<Vertice> adjacentesDe(Vertice vertice) throws Exception {
        ArrayList<Vertice> adjacentes = new ArrayList<>();
        for (Aresta a : adj.get(vertice.id())) adjacentes.add(a.destino());
        return adjacentes;
    }

    @Override
    public void setarPeso(Vertice origem, Vertice destino, double peso) throws Exception {
        for (Aresta a : adj.get(origem.id()))
            if (a.destino().id() == destino.id())
                a.setarPeso(peso);
    }

    @Override
    public ArrayList<Aresta> arestasEntre(Vertice origem, Vertice destino) throws Exception {
        ArrayList<Aresta> entreVertices = new ArrayList<>();
        for (Aresta a : adj.get(origem.id()))
            if (a.destino().id() == destino.id())
                entreVertices.add(a);
        return entreVertices;
    }

    @Override
    public ArrayList<Vertice> vertices() {
        ArrayList<Vertice> v = new ArrayList<>();
        for (int i = 0; i < nVertices; i++) v.add(new Vertice(i));
        return v;
    }

    @Override
    public Grafo grafoTransposto() {
        Grafo g = new GrafoListaAdjacencia(nVertices);

        for (ArrayList<Aresta> arestas : adj) {
            for (Aresta a : arestas) {
                try {
                    g.adicionarAresta(a.destino(), a.origem(), a.peso());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return g;
    }

    // EXERCÍCIOS DO CORMEM

    //22.1-1
    public int grauDeSaida(Vertice v) {
        return adj.get(v.id()).size();
    }

    //22.1-4
    @Override
    public Grafo naoOrientado() {
        Grafo g = new GrafoListaAdjacencia(nVertices);

        try {
            for (Vertice v : vertices()) {

                for (Vertice adj : adjacentesDe(v)) {
                    if (adj.id() != v.id() && !existeAresta(adj, v)) {
                        g.adicionarAresta(v, adj);
                        g.adicionarAresta(adj, v);
                    }
                }
            }
        }
        catch (Exception e) {
            System.out.println("Erro grafoNaoOrientado " + e.getMessage());
        }
        return g;
    }


}
