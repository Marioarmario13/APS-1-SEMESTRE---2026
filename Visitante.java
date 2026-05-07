package aps_1semestre_2026;

import java.time.LocalDate;

public class Visitante {
    private final String nome;
    private final String documento;
    private final String apartamento;
    private final LocalDate data;

    public Visitante(String nome, String documento, String apartamento, LocalDate data) {
        this.nome = nome.trim();
        this.documento = documento.trim().toUpperCase();
        this.apartamento = apartamento.trim().toUpperCase();
        this.data = data;
    }

    public String getNome() {
        return nome;
    }

    public String getDocumento() {
        return documento;
    }

    public String getApartamento() {
        return apartamento;
    }

    public LocalDate getData() {
        return data;
    }

    public boolean correspondeAoTermo(String termo) {
        String termoNormalizado = termo.trim().toLowerCase();
        String termoDocumento = termo.trim().toUpperCase();
        return nome.toLowerCase().contains(termoNormalizado)
                || documento.contains(termoDocumento)
                || apartamento.toLowerCase().contains(termoNormalizado);
    }

    public String[] paraCsv() {
        return new String[] {
                nome,
                documento,
                apartamento,
                data.toString()
        };
    }

    public static Visitante deCsv(String[] colunas) {
        if (colunas.length != 4) {
            throw new IllegalArgumentException("Registro de visitante invalido.");
        }

        return new Visitante(
                colunas[0],
                colunas[1],
                colunas[2],
                LocalDate.parse(colunas[3])
        );
    }

    public String resumo() {
        return String.format("%s | Doc %s | Ap %s | Data %s", nome, documento, apartamento, data);
    }
}
