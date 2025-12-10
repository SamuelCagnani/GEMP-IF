import AlgoritmoGenetico.AlgoritmoGenetico;
import AlgoritmoGenetico.AlgoritmoGeneticoConfig;
import BackTrack.PCV;
import Enums.TipoDeRepresentacao;
import Impl.*;
import grafos.*;
import  BackTrack.BackTracking;

import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final ImplementacaoAlgoritmosEmGrafos impl = new ImplementacaoAlgoritmosEmGrafos();
    private static Grafo grafo = null;


    public static void main(String[] args) {
        carregarGrafo();
        // mostrarGrafo(); // Comentado para saída limpa

        System.out.println("Escolha o método: ");
        System.out.println("1-Algoritmo genérico (Aproximado)");
        System.out.println("2-BackTracking (Tentativa e Erro)");
        String escolha = sc.nextLine().trim();

        switch (escolha) {
            case "1"-> initAlgoritmoGenetico();
            case "2" -> initBackTracking();
            default -> System.out.println("Opção inválida!");
        }

    }

    private static void initAlgoritmoGenetico() {
        MenorCaminho.setGrafoGlobal(grafo);
        AlgoritmoGenetico<MenorCaminho> ag = new AlgoritmoGenetico<>(MenorCaminho::new, AlgoritmoGeneticoConfig.SIZE_POPULATION);
        MenorCaminho mc = ag.InitCycleOfLife();

        // Garantir que sempre temos uma solução válida
        int tentativas = 0;
        while (mc.getDistanciaTotal() >= Double.MAX_VALUE / 2 && tentativas < 5) {
            mc = new MenorCaminho(); // Gerar nova solução aleatória
            tentativas++;
        }
        
        // Aplicar busca local para melhorar a solução
        mc.twoOpt();

        System.out.println((int) mc.getDistanciaTotal());
        System.out.println(mc.getCaminhoFormatado());
    }

    private static void initBackTracking() {
        BackTracking bt = new BackTracking(grafo);
        PCV resultado = bt.resolverPCV();
        System.out.println((int) resultado.getCustoTotal());
        System.out.println(resultado.getCaminho());
    }


    private static void carregarGrafo() {
        try {
            System.out.print("Digite o caminho do arquivo: ");
            String grafopath = sc.nextLine().trim();

            if (grafopath.isEmpty()) {
                System.out.println("Caminho inválido!");
                return;
            }

            grafo = impl.carregarGrafo(grafopath, TipoDeRepresentacao.LISTA_DE_ADJACENCIA);
        } catch (Exception e) {
            throw new RuntimeException("Falha ao carregar grafo: " + e.getMessage());
        }
    }

    private static void mostrarGrafo() {
        try {
            if (grafo == null) { System.out.println("Carregue um grafo primeiro."); return; }
            System.out.println("Grafo (lista de vértices e adjacentes):");
            for (Vertice u : grafo.vertices()) {
                System.out.print("Vértice " + u.id() + " -> ");
                try {
                    for (Vertice adj : grafo.adjacentesDe(u)) {
                        System.out.print(adj.id() + " ");
                    }
                } catch (Exception ignored) {}
                System.out.println();
            }
        } catch (Exception e) {
            System.out.println("Erro ao mostrar grafo: " + e.getMessage());
        }
    }
}