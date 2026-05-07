package aps_1semestre_2026;

public class Veiculo {
    private final String placa;
    private final String modelo;
    private final int moradorId;

    public Veiculo(String placa, String modelo, int moradorId) {
        this.placa = normalizarPlaca(placa);
        this.modelo = modelo.trim();
        this.moradorId = moradorId;
    }

    public String getPlaca() {
        return placa;
    }

    public String getModelo() {
        return modelo;
    }

    public int getMoradorId() {
        return moradorId;
    }

    public boolean correspondeAoTermo(String termo, String nomeMorador) {
        String termoTexto = termo.trim().toLowerCase();
        String termoPlaca = normalizarConsultaPlaca(termo);

        return placa.contains(termoPlaca)
                || modelo.toLowerCase().contains(termoTexto)
                || nomeMorador.toLowerCase().contains(termoTexto);
    }

    public String[] paraCsv() {
        return new String[] {
                placa,
                modelo,
                String.valueOf(moradorId)
        };
    }

    public static Veiculo deCsv(String[] colunas) {
        if (colunas.length != 3) {
            throw new IllegalArgumentException("Registro de veiculo invalido.");
        }

        return new Veiculo(
                colunas[0],
                colunas[1],
                Integer.parseInt(colunas[2])
        );
    }

    public static String normalizarPlaca(String placa) {
        return placa == null ? "" : placa.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
    }

    public static String normalizarConsultaPlaca(String termo) {
        return termo == null ? "" : termo.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
    }

    public String resumo() {
        return String.format("%s | %s | Morador ID %d", placa, modelo, moradorId);
    }
}
