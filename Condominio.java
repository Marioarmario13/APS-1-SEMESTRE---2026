package aps_1semestre_2026;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Condominio {
    private static final String[] CABECALHO_MORADORES = {"id", "nome", "bloco", "apartamento"};
    private static final String[] CABECALHO_VEICULOS = {"placa", "modelo", "moradorId"};
    private static final String[] CABECALHO_VISITANTES = {"nome", "documento", "apartamento", "data"};

    private final Path arquivoMoradores;
    private final Path arquivoVeiculos;
    private final Path arquivoVisitantes;

    private final List<Morador> moradores = new ArrayList<>();
    private final List<Veiculo> veiculos = new ArrayList<>();
    private final List<Visitante> visitantes = new ArrayList<>();

    public Condominio(Path pastaDados) {
        this.arquivoMoradores = pastaDados.resolve("moradores.csv");
        this.arquivoVeiculos = pastaDados.resolve("veiculos.csv");
        this.arquivoVisitantes = pastaDados.resolve("visitantes.csv");
    }

    public void carregarDados() {
        moradores.clear();
        veiculos.clear();
        visitantes.clear();

        for (List<String> registro : Csv.lerRegistros(arquivoMoradores)) {
            moradores.add(Morador.deCsv(registro.toArray(new String[0])));
        }

        for (List<String> registro : Csv.lerRegistros(arquivoVeiculos)) {
            veiculos.add(Veiculo.deCsv(registro.toArray(new String[0])));
        }

        for (List<String> registro : Csv.lerRegistros(arquivoVisitantes)) {
            visitantes.add(Visitante.deCsv(registro.toArray(new String[0])));
        }
    }

    public Morador cadastrarMorador(String nome, String bloco, String apartamento) {
        validarTextoObrigatorio(nome, "Nome do morador");
        validarTextoObrigatorio(bloco, "Bloco");
        validarTextoObrigatorio(apartamento, "Apartamento");

        boolean duplicado = moradores.stream().anyMatch(m ->
                m.getBloco().equalsIgnoreCase(bloco.trim())
                        && m.getApartamento().equalsIgnoreCase(apartamento.trim()));

        if (duplicado) {
            throw new IllegalArgumentException("Ja existe morador cadastrado neste bloco e apartamento.");
        }

        Morador morador = new Morador(proximoIdMorador(), nome, bloco, apartamento);
        moradores.add(morador);
        salvarMoradores();
        return morador;
    }

    public Veiculo cadastrarVeiculo(String placa, String modelo, int moradorId) {
        validarTextoObrigatorio(placa, "Placa");
        validarTextoObrigatorio(modelo, "Modelo");

        String placaNormalizada = Veiculo.normalizarPlaca(placa);
        if (!placaNormalizada.matches("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}")) {
            throw new IllegalArgumentException("Placa invalida. Use o padrao ABC1D23 ou ABC1234.");
        }

        Morador morador = obterMoradorPorId(moradorId)
                .orElseThrow(() -> new IllegalArgumentException("Morador nao encontrado para o ID informado."));

        boolean placaDuplicada = veiculos.stream()
                .anyMatch(v -> v.getPlaca().equalsIgnoreCase(placaNormalizada));

        if (placaDuplicada) {
            throw new IllegalArgumentException("Ja existe veiculo cadastrado com esta placa.");
        }

        Veiculo veiculo = new Veiculo(placaNormalizada, modelo, morador.getId());
        veiculos.add(veiculo);
        salvarVeiculos();
        return veiculo;
    }

    public Visitante cadastrarVisitante(String nome, String documento, String apartamento) {
        validarTextoObrigatorio(nome, "Nome do visitante");
        validarTextoObrigatorio(documento, "Documento");
        validarTextoObrigatorio(apartamento, "Apartamento");

        String documentoNormalizado = documento.trim().toUpperCase();
        if (documentoNormalizado.length() < 5) {
            throw new IllegalArgumentException("Documento invalido. Informe ao menos 5 caracteres.");
        }

        LocalDate hoje = LocalDate.now();
        boolean duplicadoHoje = visitantes.stream().anyMatch(v ->
                v.getDocumento().equalsIgnoreCase(documentoNormalizado)
                        && v.getData().equals(hoje));

        if (duplicadoHoje) {
            throw new IllegalArgumentException("Este visitante ja foi registrado hoje com o mesmo documento.");
        }

        Visitante visitante = new Visitante(nome, documentoNormalizado, apartamento, hoje);
        visitantes.add(visitante);
        salvarVisitantes();
        return visitante;
    }

    public List<Morador> listarMoradores() {
        return moradores.stream()
                .sorted(Comparator.comparingInt(Morador::getId))
                .toList();
    }

    public List<Veiculo> listarVeiculos() {
        return veiculos.stream()
                .sorted(Comparator.comparing(Veiculo::getPlaca))
                .toList();
    }

    public List<Visitante> listarVisitantesHoje() {
        LocalDate hoje = LocalDate.now();
        return visitantes.stream()
                .filter(v -> v.getData().equals(hoje))
                .sorted(Comparator.comparing(Visitante::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<Visitante> listarTodosVisitantes() {
        return visitantes.stream()
                .sorted(Comparator.comparing(Visitante::getData).reversed()
                        .thenComparing(Visitante::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Busca buscar(String termo) {
        validarTextoObrigatorio(termo, "Termo de busca");

        LinkedHashSet<Morador> moradoresEncontrados = moradores.stream()
                .filter(m -> m.correspondeAoTermo(termo))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        LinkedHashSet<Veiculo> veiculosEncontrados = veiculos.stream()
                .filter(v -> v.correspondeAoTermo(termo, nomeMoradorDoVeiculo(v)))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        LinkedHashSet<Visitante> visitantesEncontrados = visitantes.stream()
                .filter(v -> v.correspondeAoTermo(termo))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        return new Busca(
                new ArrayList<>(moradoresEncontrados),
                new ArrayList<>(veiculosEncontrados),
                new ArrayList<>(visitantesEncontrados)
        );
    }

    public Optional<Morador> obterMoradorPorId(int id) {
        return moradores.stream()
                .filter(m -> m.getId() == id)
                .findFirst();
    }

    public List<Veiculo> obterVeiculosDoMorador(int moradorId) {
        return veiculos.stream()
                .filter(v -> v.getMoradorId() == moradorId)
                .sorted(Comparator.comparing(Veiculo::getPlaca))
                .toList();
    }

    public String formatarMoradorDetalhado(Morador morador) {
        List<Veiculo> veiculosDoMorador = obterVeiculosDoMorador(morador.getId());
        String veiculosTexto = veiculosDoMorador.isEmpty()
                ? "Nenhum veiculo cadastrado"
                : veiculosDoMorador.stream()
                .map(v -> v.getPlaca() + " (" + v.getModelo() + ")")
                .collect(Collectors.joining(", "));

        return String.format(
                "ID: %d | Nome: %s | Bloco: %s | Apartamento: %s | Veiculos: %s",
                morador.getId(),
                morador.getNome(),
                morador.getBloco(),
                morador.getApartamento(),
                veiculosTexto
        );
    }

    public String formatarVeiculoDetalhado(Veiculo veiculo) {
        Morador morador = obterMoradorPorId(veiculo.getMoradorId()).orElse(null);
        String nomeMorador = morador == null ? "Morador nao encontrado" : morador.getNome();
        String endereco = morador == null
                ? "-"
                : "Bloco " + morador.getBloco() + " | Ap " + morador.getApartamento();

        return String.format(
                "Placa: %s | Modelo: %s | Morador: %s | %s",
                veiculo.getPlaca(),
                veiculo.getModelo(),
                nomeMorador,
                endereco
        );
    }

    public String formatarVisitanteDetalhado(Visitante visitante) {
        return String.format(
                "Nome: %s | Documento: %s | Apartamento: %s | Data: %s",
                visitante.getNome(),
                visitante.getDocumento(),
                visitante.getApartamento(),
                visitante.getData()
        );
    }

    public long totalVisitantesHoje() {
        LocalDate hoje = LocalDate.now();
        return visitantes.stream().filter(v -> v.getData().equals(hoje)).count();
    }

    public int totalVeiculos() {
        return veiculos.size();
    }

    public Map<String, Integer> moradoresPorBloco() {
        Map<String, Integer> mapa = new TreeMap<>();

        for (Morador morador : moradores) {
            mapa.merge(morador.getBloco(), 1, Integer::sum);
        }

        return mapa;
    }

    private int proximoIdMorador() {
        return moradores.stream()
                .map(Morador::getId)
                .max(Integer::compareTo)
                .orElse(0) + 1;
    }

    private String nomeMoradorDoVeiculo(Veiculo veiculo) {
        return obterMoradorPorId(veiculo.getMoradorId())
                .map(Morador::getNome)
                .orElse("");
    }

    private void salvarMoradores() {
        List<String[]> registros = moradores.stream()
                .sorted(Comparator.comparingInt(Morador::getId))
                .map(Morador::paraCsv)
                .toList();
        Csv.gravarRegistros(arquivoMoradores, CABECALHO_MORADORES, registros);
    }

    private void salvarVeiculos() {
        List<String[]> registros = veiculos.stream()
                .sorted(Comparator.comparing(Veiculo::getPlaca))
                .map(Veiculo::paraCsv)
                .toList();
        Csv.gravarRegistros(arquivoVeiculos, CABECALHO_VEICULOS, registros);
    }

    private void salvarVisitantes() {
        List<String[]> registros = visitantes.stream()
                .sorted(Comparator.comparing(Visitante::getData).reversed()
                        .thenComparing(Visitante::getNome, String.CASE_INSENSITIVE_ORDER))
                .map(Visitante::paraCsv)
                .toList();
        Csv.gravarRegistros(arquivoVisitantes, CABECALHO_VISITANTES, registros);
    }

    private void validarTextoObrigatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " nao pode ficar vazio.");
        }
    }
}
