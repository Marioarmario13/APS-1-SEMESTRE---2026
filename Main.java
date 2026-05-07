package aps_1semestre_2026;

import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner SC = new Scanner(System.in);
    private static final Condominio SERVICE = new Condominio(Paths.get("dados"));

    private static final String RESET = "\u001B[0m";
    private static final String VERDE = "\u001B[32m";
    private static final String CIANO = "\u001B[36m";
    private static final String AMARELO = "\u001B[33m";
    private static final String ROXO = "\u001B[35m";
    private static final String VERMELHO = "\u001B[31m";

    public static void main(String[] args) {
        try {
            SERVICE.carregarDados();
            menuPrincipal();
        } catch (Exception e) {
            erro("Falha ao iniciar o sistema: " + e.getMessage());
        } finally {
            SC.close();
        }
    }

    private static void menuPrincipal() {
        boolean executando = true;

        while (executando) {
            titulo("CondoControl");
            System.out.println(CIANO + "1" + RESET + " Insercoes");
            System.out.println(CIANO + "2" + RESET + " Listagens");
            System.out.println(CIANO + "3" + RESET + " Busca");
            System.out.println(CIANO + "4" + RESET + " Relatorios");
            System.out.println(CIANO + "0" + RESET + " Sair");

            String opcao = lerLinha("Escolha: ");

            try {
                switch (opcao) {
                    case "1" -> menuInsercao();
                    case "2" -> menuListagem();
                    case "3" -> buscarCadastros();
                    case "4" -> exibirRelatorios();
                    case "0" -> executando = false;
                    default -> erro("Opcao invalida.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                erro(e.getMessage());
            }
        }
    }

    private static void menuInsercao() {
        titulo("Insercoes");
        System.out.println("1 Morador");
        System.out.println("2 Veiculo");
        System.out.println("3 Visitante");
        System.out.println("0 Voltar");

        switch (lerLinha("Escolha: ")) {
            case "1" -> cadastrarMorador();
            case "2" -> cadastrarVeiculo();
            case "3" -> cadastrarVisitante();
            case "0" -> {
            }
            default -> erro("Opcao invalida.");
        }
    }

    private static void cadastrarMorador() {
        titulo("Novo Morador");
        String nome = lerLinha("Nome: ");
        String bloco = lerLinha("Bloco: ");
        String apartamento = lerLinha("Apartamento: ");

        Morador morador = SERVICE.cadastrarMorador(nome, bloco, apartamento);
        ok("Morador cadastrado com ID " + morador.getId() + ".");
    }

    private static void cadastrarVeiculo() {
        titulo("Novo Veiculo");

        List<Morador> moradores = SERVICE.listarMoradores();
        if (moradores.isEmpty()) {
            erro("Cadastre um morador antes de inserir veiculos.");
            return;
        }

        System.out.println("Moradores disponiveis:");
        for (Morador morador : moradores) {
            System.out.println(morador.resumo());
        }

        String placa = lerLinha("Placa: ");
        String modelo = lerLinha("Modelo: ");
        int moradorId = lerInteiro("ID do morador: ");

        Veiculo veiculo = SERVICE.cadastrarVeiculo(placa, modelo, moradorId);
        ok("Veiculo cadastrado: " + veiculo.getPlaca() + ".");
    }

    private static void cadastrarVisitante() {
        titulo("Novo Visitante");
        String nome = lerLinha("Nome: ");
        String documento = lerLinha("Documento: ");
        String apartamento = lerLinha("Apartamento: ");

        Visitante visitante = SERVICE.cadastrarVisitante(nome, documento, apartamento);
        ok("Visitante registrado para a data " + visitante.getData() + ".");
    }

    private static void menuListagem() {
        titulo("Listagens");
        System.out.println("1 Moradores");
        System.out.println("2 Veiculos");
        System.out.println("3 Visitantes de hoje");
        System.out.println("4 Todos os visitantes");
        System.out.println("0 Voltar");

        switch (lerLinha("Escolha: ")) {
            case "1" -> listarMoradores();
            case "2" -> listarVeiculos();
            case "3" -> listarVisitantesHoje();
            case "4" -> listarTodosVisitantes();
            case "0" -> {
            }
            default -> erro("Opcao invalida.");
        }
    }

    private static void listarMoradores() {
        titulo("Moradores");
        List<Morador> moradores = SERVICE.listarMoradores();

        if (moradores.isEmpty()) {
            aviso("Nenhum morador cadastrado.");
            pause();
            return;
        }

        for (Morador morador : moradores) {
            System.out.println(SERVICE.formatarMoradorDetalhado(morador));
        }

        pause();
    }

    private static void listarVeiculos() {
        titulo("Veiculos");
        List<Veiculo> veiculos = SERVICE.listarVeiculos();

        if (veiculos.isEmpty()) {
            aviso("Nenhum veiculo cadastrado.");
            pause();
            return;
        }

        for (Veiculo veiculo : veiculos) {
            System.out.println(SERVICE.formatarVeiculoDetalhado(veiculo));
        }

        pause();
    }

    private static void listarVisitantesHoje() {
        titulo("Visitantes de Hoje");
        List<Visitante> visitantes = SERVICE.listarVisitantesHoje();

        if (visitantes.isEmpty()) {
            aviso("Nenhum visitante registrado hoje.");
            pause();
            return;
        }

        for (Visitante visitante : visitantes) {
            System.out.println(SERVICE.formatarVisitanteDetalhado(visitante));
        }

        pause();
    }

    private static void listarTodosVisitantes() {
        titulo("Historico de Visitantes");
        List<Visitante> visitantes = SERVICE.listarTodosVisitantes();

        if (visitantes.isEmpty()) {
            aviso("Nenhum visitante cadastrado.");
            pause();
            return;
        }

        for (Visitante visitante : visitantes) {
            System.out.println(SERVICE.formatarVisitanteDetalhado(visitante));
        }

        pause();
    }

    private static void buscarCadastros() {
        titulo("Busca");
        String termo = lerLinha("Digite nome, placa, documento, bloco, apartamento ou modelo: ");
        Busca resultado = SERVICE.buscar(termo);

        if (resultado.estaVazio()) {
            aviso("Nenhum cadastro encontrado.");
            pause();
            return;
        }

        if (!resultado.getMoradores().isEmpty()) {
            System.out.println(AMARELO + "\nMoradores encontrados" + RESET);
            for (Morador morador : resultado.getMoradores()) {
                System.out.println(SERVICE.formatarMoradorDetalhado(morador));
            }
        }

        if (!resultado.getVeiculos().isEmpty()) {
            System.out.println(AMARELO + "\nVeiculos encontrados" + RESET);
            for (Veiculo veiculo : resultado.getVeiculos()) {
                System.out.println(SERVICE.formatarVeiculoDetalhado(veiculo));
            }
        }

        if (!resultado.getVisitantes().isEmpty()) {
            System.out.println(AMARELO + "\nVisitantes encontrados" + RESET);
            for (Visitante visitante : resultado.getVisitantes()) {
                System.out.println(SERVICE.formatarVisitanteDetalhado(visitante));
            }
        }

        pause();
    }

    private static void exibirRelatorios() {
        titulo("Relatorios");
        System.out.println("Visitantes hoje: " + SERVICE.totalVisitantesHoje());
        System.out.println("Total de veiculos: " + SERVICE.totalVeiculos());
        System.out.println("Moradores por bloco:");

        Map<String, Integer> moradoresPorBloco = SERVICE.moradoresPorBloco();
        if (moradoresPorBloco.isEmpty()) {
            System.out.println("Nenhum morador cadastrado.");
        } else {
            moradoresPorBloco.forEach((bloco, quantidade) ->
                    System.out.println("Bloco " + bloco + ": " + quantidade));
        }

        pause();
    }

    private static int lerInteiro(String mensagem) {
        String valor = lerLinha(mensagem);

        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe um numero inteiro valido.");
        }
    }

    private static String lerLinha(String mensagem) {
        System.out.print(mensagem);
        return SC.nextLine();
    }

    private static void titulo(String texto) {
        System.out.println(ROXO + "\n========================");
        System.out.println(" " + texto);
        System.out.println("========================" + RESET);
    }

    private static void ok(String mensagem) {
        System.out.println(VERDE + mensagem + RESET);
        pause();
    }

    private static void aviso(String mensagem) {
        System.out.println(AMARELO + mensagem + RESET);
    }

    private static void erro(String mensagem) {
        System.out.println(VERMELHO + mensagem + RESET);
        pause();
    }

    private static void pause() {
        System.out.print("\nENTER para continuar...");
        SC.nextLine();
    }
}
