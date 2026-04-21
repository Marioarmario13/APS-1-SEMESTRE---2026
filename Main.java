package aps_1semestre_2026;

import java.util.*;
import java.time.LocalDate;

public class Main {

    static Scanner sc = new Scanner(System.in);

    static List<Morador> moradores = new ArrayList<>();
    static List<Veiculo> veiculos = new ArrayList<>();
    static List<Visitante> visitantes = new ArrayList<>();

    // CORES
    static final String RESET = "\u001B[0m";
    static final String VERDE = "\u001B[32m";
    static final String CIANO = "\u001B[36m";
    static final String AMARELO = "\u001B[33m";
    static final String ROXO = "\u001B[35m";
    static final String VERMELHO = "\u001B[31m";

    public static void main(String[] args) {
        menu();
    }

    static void menu() {
        while (true) {
            titulo("🏢 CONDOCONTROL PRO");

            System.out.println(CIANO+"1"+RESET+" Inserções");
            System.out.println(CIANO+"2"+RESET+" Listagens");
            System.out.println(CIANO+"3"+RESET+" Ordenações");
            System.out.println(CIANO+"4"+RESET+" Buscas");
            System.out.println(CIANO+"5"+RESET+" Relatórios");
            System.out.println(CIANO+"0"+RESET+" Sair");

            System.out.print("\nEscolha: ");
            String op = sc.nextLine();

            switch (op) {
                case "1": inserir(); break;
                case "2": listar(); break;
                case "3": ordenar(); break;
                case "4": buscar(); break;
                case "5": relatorios(); break;
                case "0": return;
                default: erro("Opção inválida");
            }
        }
    }

    // ===== INSERÇÃO =====
    static void inserir() {
        titulo("Inserção");

        System.out.println("1 Morador");
        System.out.println("2 Veículo");
        System.out.println("3 Visitante");

        String op = sc.nextLine();

        switch (op) {
            case "1":
                System.out.print("Nome: ");
                String nome = sc.nextLine();

                System.out.print("Bloco: ");
                String bloco = sc.nextLine();

                System.out.print("Ap: ");
                String ap = sc.nextLine();

                if(nome.isEmpty() || bloco.isEmpty() || ap.isEmpty()){
                    erro("Cadastro incompleto!");
                    return;
                }

                moradores.add(new Morador(moradores.size()+1, nome, bloco, ap));
                ok("Morador cadastrado");
                break;

            case "2":
                System.out.print("Placa: ");
                String placa = sc.nextLine().toUpperCase();

                if(!placa.matches("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}")){
                    erro("Placa inválida");
                    return;
                }

                System.out.print("Modelo: ");
                String modelo = sc.nextLine();

                System.out.print("ID morador: ");
                int id = Integer.parseInt(sc.nextLine());

                if(id <= 0 || id > moradores.size()){
                    erro("Morador não existe");
                    return;
                }

                veiculos.add(new Veiculo(placa, modelo, id));
                ok("Veículo cadastrado");
                break;

            case "3":
                System.out.print("Nome: ");
                String n = sc.nextLine();

                System.out.print("Doc: ");
                String doc = sc.nextLine();

                for(Visitante v: visitantes){
                    if(v.documento.equals(doc) && v.data.equals(LocalDate.now())){
                        erro("Visitante duplicado hoje");
                        return;
                    }
                }

                System.out.print("Ap: ");
                int apt = Integer.parseInt(sc.nextLine());

                visitantes.add(new Visitante(n, doc, apt));
                ok("Visitante registrado");
                break;
        }
    }

    // ===== LISTAGEM =====
    static void listar() {
        titulo("Listagem");

        System.out.println("1 Moradores");
        System.out.println("2 Veículos");
        System.out.println("3 Visitantes hoje");

        String op = sc.nextLine();

        switch (op) {
            case "1":
                for(Morador m: moradores){
                    System.out.println(m.id+" - "+m.nome+" (Bloco "+m.bloco+")");
                }
                break;

            case "2":
                for(Veiculo v: veiculos){
                    System.out.println(v.placa+" - "+v.modelo+" (Morador "+v.moradorId+")");
                }
                break;

            case "3":
                for(Visitante v: visitantes){
                    if(v.data.equals(LocalDate.now())){
                        System.out.println(v.nome+" - Ap "+v.apartamento);
                    }
                }
                break;
        }

        pause();
    }

    // ===== ORDENAÇÃO =====
    static void ordenar() {
        moradores.sort(Comparator.comparing(m -> m.nome));
        veiculos.sort(Comparator.comparing(v -> v.placa));
        ok("Ordenado com sucesso");
    }

    // ===== BUSCA =====
    static void buscar() {
        titulo("Busca");

        System.out.println("1 Nome");
        System.out.println("2 Placa");

        String op = sc.nextLine();

        if(op.equals("1")){
            System.out.print("Nome: ");
            String n = sc.nextLine();

            moradores.stream()
                    .filter(m -> m.nome.toLowerCase().contains(n.toLowerCase()))
                    .forEach(m -> System.out.println(m.nome));
        } else {
            System.out.print("Placa: ");
            String p = sc.nextLine();

            veiculos.stream()
                    .filter(v -> v.placa.contains(p))
                    .forEach(v -> System.out.println(v.placa));
        }

        pause();
    }

    // ===== RELATÓRIOS =====
    static void relatorios() {
        titulo("Relatórios");

        long hoje = visitantes.stream()
                .filter(v -> v.data.equals(LocalDate.now())).count();

        System.out.println("Visitantes hoje: "+hoje);
        System.out.println("Veículos: "+veiculos.size());

        Map<String,Integer> mapa = new HashMap<>();

        for(Morador m: moradores){
            mapa.put(m.bloco, mapa.getOrDefault(m.bloco,0)+1);
        }

        mapa.forEach((b,q)-> System.out.println("Bloco "+b+": "+q));

        pause();
    }

    // ===== UI =====
    static void titulo(String t){
        System.out.println(ROXO+"\n========================");
        System.out.println(" "+t);
        System.out.println("========================"+RESET);
    }

    static void ok(String msg){
        System.out.println(VERDE+msg+RESET);
        pause();
    }

    static void erro(String msg){
        System.out.println(VERMELHO+msg+RESET);
        pause();
    }

    static void pause(){
        System.out.print("\nENTER...");
        sc.nextLine();
    }
}
