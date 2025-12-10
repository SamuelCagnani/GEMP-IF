package Impl;

import Enums.MutationType;
import Intefaces.Individuo;
import grafos.Aresta;
import grafos.Grafo;
import grafos.Vertice;
import java.util.*;

public class MenorCaminho implements Individuo {
    private static Grafo grafo;
    private Random random = new Random();
    private List<Vertice> ordemVertices;
    private double valor;
    private boolean fitnessCalculado;

    public static void setGrafoGlobal(Grafo g) {
        grafo = g;
    }

    public MenorCaminho() {
        this.ordemVertices = new ArrayList<>();
        this.valor = Double.MAX_VALUE;
        this.fitnessCalculado = false;
        if (grafo != null) {
            gerarRandom();
        }
    }

    private MenorCaminho(boolean gerarAleatorio) {
        this.ordemVertices = new ArrayList<>();
        this.valor = Double.MAX_VALUE;
        this.fitnessCalculado = false;
        if (gerarAleatorio && grafo != null) {
            gerarRandom();
        }
    }

    @Override
    public double fitness() {
        if (!fitnessCalculado) {
            calcularTamanhoCaminho();
        }
        // Para minimização: quanto menor a distância, maior o fitness
        // Usar valor muito pequeno em vez de 0 para caminhos inválidos
        return valor == Double.MAX_VALUE ? 0.000001 : 1.0 / valor;
    }

    @Override
    public void gerarRandom() {
        this.ordemVertices = new ArrayList<>(grafo.vertices()); // Copiar vértices do grafo
        Collections.shuffle(ordemVertices, random);
        fitnessCalculado = false;
    }

    @Override
    public Individuo crossover(Individuo outro) {
        MenorCaminho pai2 = (MenorCaminho) outro;
        MenorCaminho filho = new MenorCaminho(false); // Não gerar aleatório
        
        // Verificação de segurança
        if (ordemVertices.isEmpty() || pai2.ordemVertices.isEmpty()) {
            return filho; // Retorna filho vazio se algum pai está vazio
        }
        
        int corte = random.nextInt(ordemVertices.size());
        
        // Copiar primeira parte do pai1
        for (int i = 0; i < corte; i++) {
            filho.ordemVertices.add(this.ordemVertices.get(i));
        }
        
        // Adicionar vértices do pai2 que não estão no filho (mantendo ordem do pai2)
        Set<Vertice> jaAdicionados = new HashSet<>(filho.ordemVertices);
        
        for (Vertice v : pai2.ordemVertices) {
            if (!jaAdicionados.contains(v)) {
                filho.ordemVertices.add(v);
                jaAdicionados.add(v);
            }
        }
        
        // Garantir que todos os vértices do grafo estão presentes
        for (Vertice v : grafo.vertices()) {
            if (!jaAdicionados.contains(v)) {
                filho.ordemVertices.add(v);
                jaAdicionados.add(v);
            }
        }
        
        filho.fitnessCalculado = false;
        return filho;
    }

    @Override
    public void mutate(MutationType mType) {
        switch (mType) {
            case SWAP -> swapMutate();
            case INSERTION -> insertionMutate();
            case MIX -> mixMutate();
            case INVERSION -> inversionMutate();
            default -> swapMutate();
        }
    }

    @Override
    public Individuo clone() {
        MenorCaminho copia = new MenorCaminho(false); // Não gerar aleatório
        copia.ordemVertices = new ArrayList<>(ordemVertices);
        copia.valor = this.valor;
        copia.fitnessCalculado = this.fitnessCalculado;
        return copia;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Vertice v : ordemVertices) {
           sb.append(v.id()).append(" -> ");
        }
        sb.append(ordemVertices.get(0).id()); // Retorno ao início
        sb.append(" (Distância: ").append(String.format("%.1f", valor)).append(")");
        return sb.toString();
    }

    public double getDistanciaTotal() {
        if (!fitnessCalculado) {
            calcularTamanhoCaminho();
        }
        // Se não encontrou solução válida, tentar gerar algumas aleatórias
        int tentativas = 0;
        while (valor == Double.MAX_VALUE && tentativas < 10) {
            gerarRandom();
            calcularTamanhoCaminho();
            tentativas++;
        }
        return valor;
    }
    
    public String getCaminhoFormatado() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ordemVertices.size(); i++) {
            sb.append(ordemVertices.get(i).id());
            if (i < ordemVertices.size() - 1) {
                sb.append(" - ");
            }
        }
        sb.append(" - ").append(ordemVertices.get(0).id()); // Retorno ao início
        return sb.toString();
    }

    private double calcularTamanhoCaminho() {
        if (ordemVertices.size() != grafo.numeroDeVertices()) {
            this.valor = Double.MAX_VALUE;
            this.fitnessCalculado = true;
            return Double.MAX_VALUE;
        }

        double soma = 0.0;
        
        // Calcular distância entre vértices consecutivos
        for (int i = 0; i < ordemVertices.size() - 1; i++) {
            try {
                ArrayList<Aresta> arestas = grafo.arestasEntre(ordemVertices.get(i), ordemVertices.get(i + 1));
                if (!arestas.isEmpty()) {
                    soma += arestas.get(0).peso();
                } else {
                    this.valor = Double.MAX_VALUE;
                    this.fitnessCalculado = true;
                    return Double.MAX_VALUE;
                }
            } catch (Exception e) {
                this.valor = Double.MAX_VALUE;
                this.fitnessCalculado = true;
                return Double.MAX_VALUE;
            }
        }

        // Adicionar aresta de retorno ao início
        try {
            ArrayList<Aresta> arestas = grafo.arestasEntre(ordemVertices.get(ordemVertices.size() - 1), ordemVertices.get(0));
            if (!arestas.isEmpty()) {
                soma += arestas.get(0).peso();
            } else {
                this.valor = Double.MAX_VALUE;
                this.fitnessCalculado = true;
                return Double.MAX_VALUE;
            }
        } catch (Exception e) {
            this.valor = Double.MAX_VALUE;
            this.fitnessCalculado = true;
            return Double.MAX_VALUE;
        }

        this.valor = soma;
        this.fitnessCalculado = true;
        return soma;
    }

    private void swapMutate() {
        if (ordemVertices.size() > 1) {
            int i = random.nextInt(ordemVertices.size());
            int j = random.nextInt(ordemVertices.size());
            Collections.swap(ordemVertices, i, j);
            fitnessCalculado = false;
        }
    }

    private void insertionMutate() {
        if (ordemVertices.size() > 1) {
            int i = random.nextInt(ordemVertices.size());
            int j = random.nextInt(ordemVertices.size());
            Vertice v = ordemVertices.remove(i);
            ordemVertices.add(j, v);
            fitnessCalculado = false;
        }
    }

    private void mixMutate() {
        Collections.shuffle(this.ordemVertices, random);
    }
    

    public void twoOpt() {
        boolean isBetter = true;
        int n = ordemVertices.size();
        double melhorAtual = calcularTamanhoCaminho();

        while (isBetter) {
            isBetter = false;

            for  (int i = 1; i < n - 1; i++) {
                for (int j = i + 1; j < n; j++) {
                    Collections.reverse(this.ordemVertices.subList(i, j + 1));

                    fitnessCalculado = false;
                    double tentativa = calcularTamanhoCaminho();

                    if (melhorAtual > tentativa) {
                        melhorAtual = tentativa;
                        isBetter = true;
                    }
                    else  {
                        Collections.reverse(this.ordemVertices.subList(i, j + 1));
                        fitnessCalculado = false;
                    }
                }
            }
        }
    }

    private void inversionMutate() {
        Collections.reverse(this.ordemVertices);
    }
}
