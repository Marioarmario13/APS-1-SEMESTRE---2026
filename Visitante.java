package aps_1semestre_2026;

import java.time.LocalDate;

public class Visitante {
    String nome;
    String documento;
    int apartamento;
    LocalDate data;

    public Visitante(String nome, String documento, int apartamento) {
        this.nome = nome;
        this.documento = documento;
        this.apartamento = apartamento;
        this.data = LocalDate.now();
    }
}
