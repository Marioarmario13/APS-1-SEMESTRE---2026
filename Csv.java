package aps_1semestre_2026;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Csv {
    private Csv() {
    }

    public static List<List<String>> lerRegistros(Path caminho) {
        List<List<String>> registros = new ArrayList<>();

        if (!Files.exists(caminho)) {
            return registros;
        }

        try {
            List<String> linhas = Files.readAllLines(caminho, StandardCharsets.UTF_8);

            for (int i = 1; i < linhas.size(); i++) {
                String linha = linhas.get(i).trim();
                if (!linha.isEmpty()) {
                    registros.add(separarColunas(linha));
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Nao foi possivel ler o arquivo: " + caminho, e);
        }

        return registros;
    }

    public static void gravarRegistros(Path caminho, String[] cabecalho, List<String[]> registros) {
        List<String> linhas = new ArrayList<>();
        linhas.add(juntarColunas(cabecalho));

        for (String[] registro : registros) {
            linhas.add(juntarColunas(registro));
        }

        try {
            Path pasta = caminho.getParent();
            if (pasta != null) {
                Files.createDirectories(pasta);
            }
            Files.write(caminho, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Nao foi possivel gravar o arquivo: " + caminho, e);
        }
    }

    private static List<String> separarColunas(String linha) {
        List<String> colunas = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean entreAspas = false;

        for (int i = 0; i < linha.length(); i++) {
            char caractere = linha.charAt(i);

            if (caractere == '"') {
                if (entreAspas && i + 1 < linha.length() && linha.charAt(i + 1) == '"') {
                    atual.append('"');
                    i++;
                } else {
                    entreAspas = !entreAspas;
                }
                continue;
            }

            if (caractere == ';' && !entreAspas) {
                colunas.add(atual.toString());
                atual.setLength(0);
                continue;
            }

            atual.append(caractere);
        }

        colunas.add(atual.toString());
        return colunas;
    }

    private static String juntarColunas(String[] colunas) {
        List<String> valores = new ArrayList<>();

        for (String coluna : colunas) {
            String valor = coluna == null ? "" : coluna;
            if (valor.contains(";") || valor.contains("\"") || valor.contains("\n")) {
                valor = "\"" + valor.replace("\"", "\"\"") + "\"";
            }
            valores.add(valor);
        }

        return String.join(";", valores);
    }
}
