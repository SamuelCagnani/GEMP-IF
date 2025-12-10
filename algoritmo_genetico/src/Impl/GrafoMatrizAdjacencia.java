package Impl;

import grafos.Aresta;
import grafos.Grafo;
import grafos.Vertice;

import java.util.ArrayList;

public class GrafoMatrizAdjacencia implements Grafo {

    private int nVertices;
    private double[][] adj;

    public GrafoMatrizAdjacencia(int nVertices) {
        this.nVertices = nVertices;
        adj = new double[nVertices][nVertices];
    }

    @Override
    public void adicionarAresta(Vertice origem, Vertice destino) throws Exception {
        adicionarAresta(origem, destino, 1.0);
    }

    @Override
    public void adicionarAresta(Vertice origem, Vertice destino, double peso) throws Exception {
        if (origem.id() > nVertices || destino.id() > nVertices)
            throw new Exception("Id do vértice não permitido");
        adj[origem.id()][destino.id()] = peso;
    }

    @Override
    public boolean existeAresta(Vertice origem, Vertice destino) {
        //Olhar na coluna origem e na linha destino se é diferente de 0

        return adj[origem.id()][destino.id()] != 0.0;
    }

    @Override
    public int grauDoVertice(Vertice vertice) throws Exception {
       if (vertice.id() < 0 || vertice.id() >= nVertices)
           throw new Exception("Vértice inválido!");

       int grau = 0;
       for (int i = 0; i < nVertices; i++) {
           if (adj[vertice.id()][i] != 0) {
               grau++;
           }
           if (adj[i][vertice.id()] != 0) {
               grau++;
           }
       }
       return  grau;
    }

    @Override
    public int numeroDeVertices() {
        return nVertices;
    }

    @Override
    public int numeroDeArestas() {
        int total = 0;
        for (int i = 0; i < nVertices; i++) {
            for (int j = 0; j < nVertices; j++) {
                if (adj[i][j] != 0)
                    total++;
            }
        }
        return total;
    }

    @Override
    public ArrayList<Vertice> adjacentesDe(Vertice vertice) throws Exception {
       if (vertice.id() > nVertices || vertice.id() < 0)
           throw new Exception("ID do vértice inválido!");

       int index = vertice.id();
       ArrayList<Vertice> adjacentes = new ArrayList<>();

       for (int i = 0; i < nVertices; i++) {
           if (adj[index][i] != 0.0)
               adjacentes.add(new Vertice(i));
       }
       return adjacentes;
    }

    @Override
    public void setarPeso(Vertice origem, Vertice destino, double peso) throws Exception {
        if (origem.id() > nVertices || destino.id() > nVertices)
            throw new Exception("ID inválido não permitido!");
        if (peso <= 0)
            throw new Exception("Peso menores ou iguais a 0 não são permitdos!");

        adj[origem.id()][destino.id()] = peso;
    }

    @Override
    public ArrayList<Aresta> arestasEntre(Vertice origem, Vertice destino) throws Exception {
        ArrayList<Aresta> entreVertices = new ArrayList<>();

        double peso1 = adj[origem.id()][destino.id()];
        double peso2 = adj[destino.id()][origem.id()];

        if (origem.id() == destino.id() && peso1 != 0)
            entreVertices.add(new Aresta(origem, destino, peso1));
        else {
            if (peso1 != 0)
                entreVertices.add(new Aresta(origem, destino, peso1));
        }

        return entreVertices;
    }

    @Override
    public ArrayList<Vertice> vertices() {
        ArrayList<Vertice> v = new ArrayList<>();
        for (int i = 0; i < nVertices; i++) v.add(new Vertice(i));
        return v;
    }

    public Grafo grafoTransposto() {
        Grafo g = new GrafoMatrizAdjacencia(nVertices);
        for (int i = 0; i < nVertices; i++) {
            for (int j = 0; j < nVertices; j++) {
                try {
                    g.adicionarAresta(new Vertice(j), new Vertice(i), adj[i][j]);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return g;
    }

    @Override
    public Grafo naoOrientado() {
        return null;
    }

    public boolean sovedouroUniversal() {
        int candidato = 0;

        for (int i = 1; i < nVertices; i++) {
            if (adj[candidato][i] > 0) {
                candidato = i;
            }
        }

        for (int i = 0; i < nVertices; i++) {
            if (adj[candidato][i] > 0)
                return false;
            else if (candidato != i && adj[i][candidato] == 0)
                return false;
        }

        return true;
    }
}