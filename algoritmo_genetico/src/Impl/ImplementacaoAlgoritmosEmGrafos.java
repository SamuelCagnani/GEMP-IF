package Impl;

import Enums.TipoDeRepresentacao;
import grafos.*;

import java.util.*;


public class ImplementacaoAlgoritmosEmGrafos implements AlgoritmosEmGrafos {

    private int[] dfsD, dfsF;
    private int[] bfsD, bfsPi;
    private Map<String, Collection<Aresta>> dfsClassificacao;
    private boolean DFSEXECUTED = false;

    @Override
    public Grafo carregarGrafo(String path, TipoDeRepresentacao t) throws Exception {
        FileManager fm = new FileManager();
        ArrayList<String> linhas = fm.stringReader(path);
        int n = Integer.parseInt(linhas.getFirst().trim());
        Grafo g;

        switch (t) {
            case TipoDeRepresentacao.MATRIZ_DE_ADJACENCIA -> g = new GrafoMatrizAdjacencia(n);
            case TipoDeRepresentacao.LISTA_DE_ADJACENCIA -> g = new GrafoListaAdjacencia(n);
            case TipoDeRepresentacao.MATRIZ_DE_INCIDENCIA -> g = new GrafoMatrizIncidencia(n);
            default -> throw new Exception("Tipo de representação inválida!");
        }

        for (int i = 1; i < linhas.size(); i++) {
            String linha = linhas.get(i).trim();
            if (linha.isEmpty()) continue;

            int idx = linha.indexOf(' ');
            int origem = Integer.parseInt(idx == -1 ? linha : linha.substring(0, idx).trim());
            if (idx == -1) continue; // sem arestas
            Vertice vOrigem = new Vertice(origem);

            String conexoes = linha.substring(idx + 1).trim(); // tudo após o primeiro espaço
            String[] destinos = conexoes.split(";");
            for (String destinoPeso : destinos) {
                destinoPeso = destinoPeso.trim();
                if (destinoPeso.isEmpty()) continue;
                String[] dp = destinoPeso.split("-");
                int destino = Integer.parseInt(dp[0].trim());
                double peso = Double.parseDouble(dp[1].trim());
                g.adicionarAresta(vOrigem, new Vertice(destino), peso);
            }
        }
        return g;
    }

    // ------------------ BUSCA EM PROFUNDIDADE E UTILITÁRIOS------------------
    @Override
    public Collection<Aresta> buscaEmProfundidade(Grafo g, Vertice v) {
        int n = g.numeroDeVertices();
        int[] cor = new int[n];
        dfsD = new int[n];
        dfsF = new int[n];
        int[] tempo = {0};


        dfsClassificacao = new HashMap<>();
        dfsClassificacao.put("Arvore", new ArrayList<>());
        dfsClassificacao.put("Retorno", new ArrayList<>());
        dfsClassificacao.put("Avanco", new ArrayList<>());
        dfsClassificacao.put("Cruzamento", new ArrayList<>());

       try {

           if (cor[v.id()] == 0) {
               DFS_Visit(g, v, cor, tempo);
           }

       }
       catch (Exception e) {
           System.out.println("Erro DFS: " + e.getMessage());
       }

       DFSEXECUTED = true;

       System.out.println("Vértice | Descoberta | Finalização");
       for (int i = 0; i < n; i++) {
           System.out.printf("%7d %7d %10d\n", i, dfsD[i], dfsF[i]);
       }

       return dfsClassificacao.get("Arvore");

    }

    private void DFS_Visit(Grafo g, Vertice v, int[] cor, int[] tempo) {
        cor[v.id()] = 1;     // CINZA;
        tempo[0]++;
        dfsD[v.id()] = tempo[0];

        try {
            for (Vertice u : g.adjacentesDe(v)) {
                if (cor[u.id()] == 0) {
                    dfsClassificacao.get("Arvore").addAll(g.arestasEntre(v, u));        // Na teoria essas são as arestas de árvores
                    DFS_Visit(g, u, cor, tempo);
                }
                else if (cor[u.id()] == 1) {
                   dfsClassificacao.get("Retorno").addAll(g.arestasEntre(v, u));
                }
                else if (cor[u.id()] == 2) {
                    if (dfsD[v.id()] < dfsD[u.id()]) {
                       dfsClassificacao.get("Avanco").addAll(g.arestasEntre(v, u));
                    }
                    else {
                        dfsClassificacao.get("Cruzamento").addAll(g.arestasEntre(v, u));
                    }
                }
            }

            cor[v.id()] = 2;    // PRETO
            tempo[0]++;
            dfsF[v.id()] = tempo[0];
        }
        catch (Exception e) {
            System.out.println("Erro adjacentesDe: " + e.getMessage());
        }
    }

    private boolean DFS_Visit_Ciclo(Grafo g, Vertice v, int[] cor) {
        cor[v.id()] = 1;

        try {
            for (Vertice adj : g.adjacentesDe(v)) {
                if (cor[adj.id()] == 0) {
                    if (DFS_Visit_Ciclo(g, adj, cor))
                        return true;
                }
                else if (cor[adj.id()] == 1) {
                    return true;
                }
            }
            cor[v.id()] = 2;
        }
        catch (Exception e) {
            System.out.println("Erro em DFS_Visit -> " + e.getMessage());
        }
        return false;
    }

    public void buscaEmProfundidade(Grafo g, Vertice v, boolean pilha) {
        int n = g.numeroDeVertices();
        dfsF = new int[n];
        dfsD = new int[n];
        int[] cor = new int[n];
        int tempo = 0;

        Arrays.fill(cor, 0);
        Arrays.fill(dfsF, 0);
        Arrays.fill(dfsD, 0);

        Stack<Vertice> stack = new Stack<>();
        stack.push(v);
        cor[v.id()] = 1;
        dfsD[v.id()] = tempo = tempo + 1;

        while (!stack.isEmpty()) {
            Vertice vertice = stack.pop();

            try {
                for (Vertice u : g.adjacentesDe(vertice)) {
                    if (cor[u.id()] == 0) {
                        dfsD[u.id()] = tempo;
                        cor[u.id()] = 1;
                        stack.push(u);
                        tempo++;
                    }
                }
                dfsF[vertice.id()] = tempo = tempo + 1;
                cor[vertice.id()] = 2;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }
    }
    // -----------------------------------------------------------------------

    // ------------------ RETORNO DA CLASSIFICAÇÃO DE ARESTAS------------------
    @Override
    public Collection<Aresta> arestasDeArvore(Grafo g) {
        if (DFSEXECUTED)
            return dfsClassificacao.get("Arvore");
        else {
            System.out.println("Execute a DFS antes de usar essa função");
            return null;
        }
    }

    @Override
    public Collection<Aresta> arestasDeRetorno(Grafo g) {
        if (DFSEXECUTED)
            return dfsClassificacao.get("Retorno");
        else {
            System.out.println("Execute a DFS antes de usar essa função");
            return null;
        }
    }

    @Override
    public Collection<Aresta> arestasDeAvanco(Grafo g) {
        if (DFSEXECUTED)
            return dfsClassificacao.get("Avanco");
        else {
            System.out.println("Execute a DFS antes de usar essa função");
            return null;
        }
    }

    @Override
    public Collection<Aresta> arestasDeCruzamento(Grafo g) {
        if (DFSEXECUTED)
            return dfsClassificacao.get("Cruzamento");
        else {
            System.out.println("Execute a DFS antes de usar essa função");
            return null;
        }
    }

    // -----------------------------------------------------------------------

    @Override
    public Collection<Aresta> buscaEmLargura(Grafo g, Vertice v) {
        int n = g.numeroDeVertices();
        int[] cor = new int[n];
        bfsD = new int[n];
        bfsPi = new int[n];
        LinkedList<Vertice> fila = new LinkedList<>();
        ArrayList<Aresta> arvore = new ArrayList<>();

        for (int i = 0; i < n; i++) {
           if (i != v.id()) {
               bfsD[i] = Integer.MAX_VALUE;   // para representar o infinito
               bfsPi[i] = -1;                 // para representar o null
           }
        }
        cor[v.id()] = 1;
        bfsD[v.id()] = 0;
        bfsPi[v.id()] = -1;
        fila.add(v);

        while (!fila.isEmpty()) {
           Vertice u = fila.pop();
           try {
               for (Vertice adj: g.adjacentesDe(u)) {
                    arvore.addAll(g.arestasEntre(u, adj));
                    if (cor[adj.id()] == 0) {
                        cor[adj.id()] = 1;
                        bfsD[adj.id()] = bfsD[u.id()] + 1;
                        bfsPi[adj.id()] = u.id();
                        fila.add(adj);
                    }
               }
               cor[u.id()] = 2;
           }
           catch (Exception e) {
               System.out.println(e);
           }
        }

       return arvore;
    }

    @Override
    public boolean existeCiclo(Grafo g) {
        int n = g.numeroDeVertices();
        int[] cor = new int[n];
        boolean ciclo = false;

        for (int i = 0; i < n; i++) {
            if (cor[i] == 0)
                ciclo = DFS_Visit_Ciclo(g, new Vertice(i), cor);
        }
        return ciclo;
    }

    @Override
    public Grafo componentesFortementeConexos(Grafo g) {
        int n = g.numeroDeVertices();
        Grafo transposto = g.grafoTransposto();
        int[] cor = new int[n];
        int[] tempo = {0};

        for (int i = 0; i < n; i++) {
            if (cor[i] == 0)
                DFS_Visit(g, Objects.requireNonNull(getVerticePorID(g, i)), cor, tempo);
        }

        Integer[] ordem = new Integer[n];
        for (int i = 0; i < n; i++) ordem[i] = i;
        Arrays.sort(ordem, (a,b) -> Integer.compare(dfsF[b], dfsF[a]));

        Arrays.fill(cor, 0);
        ArrayList<Set<Vertice>> componentes = new ArrayList<>();

        for (int i : ordem) {
            if (cor[i] == 0) {
                Set<Vertice> componente = new HashSet<>();
                DFS_Visit_Componentes(transposto, getVerticePorID(transposto, i), cor, componente);
                componentes.add(componente);
            }
        }

        for (int i = 0; i < componentes.size(); i++) {
            System.out.printf("Componente %d\n", i);
            for (Vertice v : componentes.get(i)) {
                System.out.print(v.id() + " ");
            }
            System.out.println();
        }

        Grafo reduzido = new GrafoListaAdjacencia(componentes.size());
        Map<Integer, Integer> mapaComponenteVertice = new HashMap<>();

        for (int i = 0; i < componentes.size(); i++) {
           for (Vertice vertice : componentes.get(i)) {
               mapaComponenteVertice.put(vertice.id(), i);
           }
        }
        try {
            for (Set<Vertice> componente : componentes) {
                for (Vertice vertice : componente) {
                    for (Vertice adj : g.adjacentesDe(vertice)) {
                        int componenteV = mapaComponenteVertice.get(vertice.id());
                        int componenteAdj = mapaComponenteVertice.get(adj.id());

                        if (componenteV != componenteAdj) {
                            if (!reduzido.existeAresta(new Vertice(componenteV), new Vertice(componenteAdj)))
                                reduzido.adicionarAresta(new Vertice(componenteV), new Vertice(componenteAdj));
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

       return reduzido;
    }

    private void DFS_Visit_Componentes(Grafo g, Vertice v, int[] cor, Set<Vertice> componente) {
        cor[v.id()] = 1;
        componente.add(v);

        try {
            for (Vertice u : g.adjacentesDe(v)) {
                if (cor[u.id()] == 0)
                    DFS_Visit_Componentes(g, u, cor, componente);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        cor[v.id()] = 2;
    }

    // ------------------ ALGORITMO DE KRUSKAL ------------------
    // DÚVIDAS: uma pesquisa rápida me mostrou que kruskal n é usado em grafos orientados
    @Override
    public Collection<Aresta> arvoreGeradoraMinima(Grafo g) {
       ArrayList<Aresta> X = new ArrayList<>();
       ArrayList<Set<Vertice>> conjuntos = new ArrayList<>();

       for (Vertice v : g.vertices()) {
            conjuntos.add(new HashSet<>());
            conjuntos.getLast().add(v);
       }

       ArrayList<Aresta> arestasOrdenadas = new ArrayList<>();
       adicionarTodasAsArestas(g, arestasOrdenadas);
       arestasOrdenadas.sort(Comparator.comparingDouble(Aresta::peso));

       for (Aresta a : arestasOrdenadas) {
           Vertice u = a.origem();
           Vertice v = a.destino();

           Set<Vertice> conjuntoU = buscaConjunto(u, conjuntos);
           Set<Vertice> conjuntoV = buscaConjunto(v, conjuntos);

           if (conjuntoU != conjuntoV) {
               X.add(a);
               assert conjuntoV != null;
               conjuntoU.addAll(conjuntoV);
               conjuntos.remove(conjuntoV);
           }

           if (X.size() == g.numeroDeVertices() - 1)
               break;
       }

       return X;
    }

    private void adicionarTodasAsArestas(Grafo g, ArrayList<Aresta> out) {
        ArrayList<Vertice> vertices = g.vertices();

        for (Vertice v : vertices) {
            for (Vertice u : vertices) {
                try {
                    out.addAll(g.arestasEntre(v,u));
                }
                catch (Exception e) {
                    System.out.println("Erro ao adicionar aresta: " + e.getMessage());
                }
            }
        }
    }

    private Set<Vertice> buscaConjunto(Vertice v, ArrayList<Set<Vertice>> conjuntos) {
        int idProcurado = v.id();
        for (Set<Vertice> s : conjuntos) {
          for (Vertice verticeNoSet : s) {
              if (verticeNoSet.id() == idProcurado)
                  return s;
          }
        }
        return null;
    }


    @Override
    public double custoDaArvoreGeradora(Grafo g, Collection<Aresta> arestas) throws Exception {
        double custo = 0.0;
        for (Aresta a : arestas) {
            custo += a.peso();
        }
        return custo;
    }

    // -----------------------------------------------------------------------
    @Override
    public ArrayList<Aresta> caminhoMinimo(Grafo g, Vertice origem, Vertice destino) {
        int n = g.numeroDeVertices();
        double[] d = new double[n];
        int[] pi = new int[n];
        ArrayList<Vertice> Q = new ArrayList<>(g.vertices());

        for (int i = 0; i < n; i++) {
            d[i] = Double.POSITIVE_INFINITY;
            pi[i] = -1;
        }
        d[origem.id()] = 0;

        try {
            while (!Q.isEmpty()) {
                Vertice u = extraiMinimo(Q, d);

                for (Vertice v : g.adjacentesDe(u)) {
                    double peso = g.arestasEntre(u, v)
                            .stream()
                            .mapToDouble(Aresta::peso)
                            .min()
                            .orElse(Double.POSITIVE_INFINITY);
                    relaxa(u, v, peso, d, pi);
                }
            }

            ArrayList<Aresta> caminho = new ArrayList<>();
            int atual = destino.id();

            while (pi[atual] != -1) {
                Vertice pai = getVerticePorID(g, pi[atual]);
                Vertice filho = getVerticePorID(g, atual);
                caminho.add(menorArestaEntre(g, pai, filho));       // Esse gera erro na matriz de adjacencia

                atual = pi[atual];
            }
            Collections.reverse(caminho);

            return caminho;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void relaxa(Vertice u, Vertice v, double peso, double[] d, int[] pi) {
        if (d[v.id()] > d[u.id()] + peso) {
            d[v.id()] = d[u.id()] + peso;
            pi[v.id()] = u.id();
        }
    }

    private Vertice extraiMinimo(ArrayList<Vertice> Q, double[] d) {
        Vertice menor = Q.getFirst();
        for (Vertice v : Q) {
            if (d[v.id()] < d[menor.id()]) menor = v;
        }
        Q.remove(menor);
        return menor;
    }

    private Vertice getVerticePorID(Grafo g, int id) {
        for (Vertice v : g.vertices()) {
            if (v.id() == id) return v;
        }
        return null;
    }

    private Aresta menorArestaEntre(Grafo g, Vertice a, Vertice b) throws Exception {
        if (a == null || b == null)
            throw new Exception("Erro menorArestaEntre: Vertices nulos!");

        Aresta menor = g.arestasEntre(a,b).getFirst();
        for (Aresta aresta : g.arestasEntre(a,b)) {
            System.out.println(aresta.peso());
        }
        return menor;
    }


    @Override
    public double custoDoCaminhoMinimo(Grafo g, ArrayList<Aresta> arestas, Vertice origem, Vertice destino) throws Exception {
        if (arestas == null || arestas.isEmpty())
            throw new Exception("Lista de arestas vazia!");

        Vertice atual = origem;
        for (Aresta a : arestas) {
            if (a.origem().id() != atual.id())
                throw new Exception("Aresta inválida: origem esperada " + atual.id() +
                        "  recebido " + a.origem().id());
            atual = a.destino();
        }

        if (atual.id() != destino.id()) {
            throw new Exception("Caminho não chega ao destino esperado!");
        }

        double custo = 0.0;
        for (Aresta a : arestas) {
            custo += a.peso();
        }

        return custo;
    }

    @Override
    public double fluxoMaximo(Grafo g, Vertice origem, Vertice destino) {
        try {
            if (g == null) throw new IllegalArgumentException("Grafo nulo");

            ArrayList<Vertice> vertices = new ArrayList<>(g.vertices());
            int n = vertices.size();
            Map<Integer, Integer> idToIdx = new HashMap<>();
            for (int i = 0; i < n; i++) idToIdx.put(vertices.get(i).id(), i);

            Integer sIdx = idToIdx.get(origem.id());
            Integer tIdx = idToIdx.get(destino.id());
            if (sIdx == null || tIdx == null)
                throw new IllegalArgumentException("Origem/destino não pertencem ao grafo");

            double[][] cap = new double[n][n];
            for (Vertice u : vertices) {
                try {
                    for (Vertice v : g.adjacentesDe(u)) {
                        double total = g.arestasEntre(u, v)
                                .stream()
                                .mapToDouble(Aresta::peso)
                                .sum();
                        int ui = idToIdx.get(u.id());
                        int vi = idToIdx.get(v.id());
                        cap[ui][vi] += total;
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }

                double[][] residual = new double[n][n];
                for (int i = 0; i < n; i++) System.arraycopy(cap[i], 0,  residual[i], 0, n);

                double fluxoMax = 0;
                int[] parent = new int[n];

                while(BFSResidual(residual, sIdx, tIdx, parent)) {
                    double gargalo = Double.POSITIVE_INFINITY;

                    for (int v = tIdx; v != sIdx; v = parent[v]) {
                        int u = parent[v];
                        gargalo = Math.min(gargalo, residual[u][v]);
                    }
                    if (gargalo == Double.POSITIVE_INFINITY) break;

                    for (int v = tIdx; v != sIdx; v = parent[v]) {
                        int u = parent[v];
                        residual[u][v] -= gargalo;
                        residual[v][u] = +gargalo;
                    }

                    fluxoMax += gargalo;
                }
                return fluxoMax;
        } catch (Exception e) {
            throw new RuntimeException("Erro fluxoMaximo: " + e.getMessage(), e);
        }
    }

   private boolean BFSResidual(double[][] residual, int s, int t, int[] parent) {
        int n = residual.length;
        Arrays.fill(parent, -1);
        boolean[] visited = new boolean[n];
        Deque<Integer> q = new ArrayDeque<>();
        q.addLast(s);
        visited[s] = true;
        parent[s] = -1;

        while (!q.isEmpty()) {
            int u = q.removeFirst();
            for (int v = 0; v < n; v++) {
                if (!visited[v] && residual[u][v] > 0) {
                    visited[v] = true;
                    parent[v] = u;
                    if (v == t) return true;
                    q.addLast(v);
                }
            }
        }
        return false;
   }

   public boolean isSingularmenteComplexo(Grafo g) {
        throw new UnsupportedOperationException();
   }

   public Collection<Vertice> topologicalSort(Grafo g, Vertice v) {
       int n = g.numeroDeVertices();
       int[] cor = new int[n];
       int[] tempo = {0};
       ArrayList<Vertice> topo = new ArrayList<>();

       Arrays.fill(dfsD, 0);
       Arrays.fill(dfsF, 0);

       try {
           if (cor[v.id()] == 0) {
               DFS_Visit_topologica(g, v, topo, cor, tempo);
           }
       } catch (Exception e) {
           throw new RuntimeException(e);
       }

       return topo;
   }

   private void DFS_Visit_topologica(Grafo g, Vertice v, ArrayList<Vertice> topo, int[] cor, int[] tempo) {
        cor[v.id()] = 1;
        dfsD[v.id()] = tempo[0] = tempo[0] + 1;

        try {
            for (Vertice u : g.adjacentesDe(v)) {
                if (cor[u.id()] == 0) {
                    DFS_Visit_topologica(g, v, topo, cor, tempo);
                }
            }
            cor[v.id()] = 2;
            dfsF[v.id()] = tempo[0] = tempo[0] + 1;
            topo.add(v);
        } catch (Exception e) {
            System.out.println("Erro adjacentesDe: " + e.getMessage());
        }
   }


}
