package Impl;

import grafos.Aresta;
import grafos.Grafo;
import grafos.Vertice;

import java.util.ArrayList;

public class GrafoMatrizIncidencia implements Grafo {

    private int nVertices;
    private ArrayList<Aresta> arestas;
    private ArrayList<double[]>colunas;

    public GrafoMatrizIncidencia(int nVertices) {
        this.nVertices = nVertices;
        this.arestas = new ArrayList<>();
        this.colunas = new ArrayList<>();
    }

    @Override
    public void adicionarAresta(Vertice origem, Vertice destino) throws Exception {
        adicionarAresta(origem, destino, 1.0);
    }

    @Override
    public void adicionarAresta(Vertice origem, Vertice destino, double peso) throws Exception {
        if (origem.id() < 0 || origem.id() >= nVertices || destino.id() < 0 || destino.id() >= nVertices) {
            throw new Exception("Vértice fora do intervalo");
        }
        if (peso <= 0) {
            throw new Exception("Peso inválido!");
        }

        Aresta a = new Aresta(origem, destino, peso);
        arestas.add(a);

        double[] coluna = new double[nVertices];

        if (origem.id() != destino.id()) {
            coluna[origem.id()] = -peso;
            coluna[destino.id()] = peso;
        }
        else {
            coluna[origem.id()] = 2 * peso;
        }

        colunas.add(coluna);
    }

    @Override
    public boolean existeAresta(Vertice origem, Vertice destino) {
       for (double[] coluna : colunas) {
           if (coluna[origem.id()] < 0 && coluna[destino.id()] > 0)
               return true;

           if (origem.id() == destino.id() && coluna[origem.id()] != 0)
               return  true;
       }
       return false;
    }


    @Override
    public int grauDoVertice(Vertice vertice) throws Exception {
       if (vertice.id() < 0 || vertice.id() >= nVertices)
           throw new Exception("Vértice inválido!");

       int grau = 0;

       for (double[] coluna : colunas) {
           if (coluna[vertice.id()] != 0) {
               boolean laco = true;

               for (int i = 0; i < nVertices; i++) {
                   if (i != vertice.id() && coluna[i] != 0) {
                       laco = false;
                       break;
                   }
               }

               if (laco)
                   grau += 2;
               else
                   grau++;
           }
       }
       return grau;
    }

    @Override
    public int numeroDeVertices() {
        return nVertices;
    }

    @Override
    public int numeroDeArestas() {
        return arestas.size();
    }

    @Override
    public ArrayList<Vertice> adjacentesDe(Vertice vertice) throws Exception {
        if (vertice.id() < 0 || vertice.id() >= nVertices)
            throw new Exception("Vértice inválido!");

        ArrayList<Vertice> adjacentes = new ArrayList<>();


        for (double[] coluna : colunas) {
            if (coluna[vertice.id()] < 0) {
                for (int i = 0; i < nVertices; i++) {
                    if (coluna[i] > 0) {
                        adjacentes.add(new Vertice(i));
                        break;
                    }
                }
            }
            else if (coluna[vertice.id()] > 0) {
                boolean laco = true;
                for (int i = 0; i < nVertices; i++) {   // Confere se é um laço
                    if (i != vertice.id() && coluna[i] != 0) {  // Não é um laço
                       laco = false;
                    }
                }
                if (laco)
                    adjacentes.add(new Vertice(vertice.id()));

            }
        }
        return adjacentes;
    }

    @Override
    public void setarPeso(Vertice origem, Vertice destino, double peso) throws Exception {
        if (peso <= 0)
            throw new Exception("Peso inválido!");

        for (double[] coluna : colunas) {
            if (coluna[origem.id()] < 0 && coluna[destino.id()] > 0) {
                coluna[origem.id()] = -peso;
                coluna[destino.id()] = peso;
                break;
            }
        }

        for (Aresta a : arestas) {
            if (a.origem().id() == origem.id() && a.destino().id() == destino.id()) {
                a.setarPeso(peso);
                break;
            }
        }
    }

    @Override
    public ArrayList<Aresta> arestasEntre(Vertice origem, Vertice destino) throws Exception {
        ArrayList<Aresta> entreVertices = new ArrayList<>();

        for (int i = 0; i < colunas.size(); i++) {
            double[] coluna = colunas.get(i);
            if (origem.id() != destino.id()) {
                if (coluna[origem.id()] < 0 && coluna[destino.id()] > 0) {
                    entreVertices.add(arestas.get(i));
                }
            }
            else {
                if (coluna[origem.id()] == 2 * arestas.get(i).peso()) {
                    entreVertices.add(arestas.get(i));
                }
            }
        }

        return entreVertices;
    }

    @Override
    public ArrayList<Vertice> vertices() {
        ArrayList<Vertice> vertices = new ArrayList<>();
        for (int i = 0; i < nVertices; i++) {
           vertices.add(new Vertice(i));
        }
        return vertices;
    }

    @Override
    public Grafo grafoTransposto() {
        Grafo g = new GrafoMatrizIncidencia(nVertices);

        for (int i = 0; i < colunas.size(); i++) {
            double[] coluna = colunas.get(i);
            int origem = -1;
            int destino = -1;
            double peso = arestas.get(i).peso();

            for (int v = 0; v < nVertices; v++) {
                if (coluna[v] < 0)
                    origem = v;
                else if (coluna[v] > 0 && coluna[v] != 2 * peso)
                    destino = v;
                else if (coluna[v] == 2 * peso) {
                    origem = v;
                    destino = v;
                }
            }

            try {
                g.adicionarAresta(new Vertice(destino), new Vertice(origem), peso);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return g;
    }

    @Override
    public Grafo naoOrientado() {
        return null;
    }
}
