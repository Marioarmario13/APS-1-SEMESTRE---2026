package aps_1semestre_2026;

public class Morador {
    private final int id;
    private final String nome;
    private final String bloco;
    private final String apartamento;

    public Morador(int id, String nome, String bloco, String apartamento) {
        this.id = id;
        this.nome = nome.trim();
        this.bloco = bloco.trim().toUpperCase();
        this.apartamento = apartamento.trim().toUpperCase();
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getBloco() {
        return bloco;
    }

    public String getApartamento() {
        return apartamento;
    }

    public boolean correspondeAoTermo(String termo) {
        String termoNormalizado = termo.trim().toLowerCase();
        return nome.toLowerCase().contains(termoNormalizado)
                || bloco.toLowerCase().contains(termoNormalizado)
                || apartamento.toLowerCase().contains(termoNormalizado);
    }

    public String[] paraCsv() {
        return new String[] {
                String.valueOf(id),
                nome,
                bloco,
                apartamento
        };
    }

    public static Morador deCsv(String[] colunas) {
        if (colunas.length != 4) {
            throw new IllegalArgumentException("Registro de morador invalido.");
        }

        return new Morador(
                Integer.parseInt(colunas[0]),
                colunas[1],
                colunas[2],
                colunas[3]
        );
    }

    public String resumo() {
        return String.format("ID %d | %s | Bloco %s | Ap %s", id, nome, bloco, apartamento);
    }
}
