package aps_1semestre_2026;

import java.util.Collections;
import java.util.List;

public class Busca {
    private final List<Morador> moradores;
    private final List<Veiculo> veiculos;
    private final List<Visitante> visitantes;

    public Busca(List<Morador> moradores, List<Veiculo> veiculos, List<Visitante> visitantes) {
        this.moradores = List.copyOf(moradores);
        this.veiculos = List.copyOf(veiculos);
        this.visitantes = List.copyOf(visitantes);
    }

    public List<Morador> getMoradores() {
        return Collections.unmodifiableList(moradores);
    }

    public List<Veiculo> getVeiculos() {
        return Collections.unmodifiableList(veiculos);
    }

    public List<Visitante> getVisitantes() {
        return Collections.unmodifiableList(visitantes);
    }

    public boolean estaVazio() {
        return moradores.isEmpty() && veiculos.isEmpty() && visitantes.isEmpty();
    }
}
