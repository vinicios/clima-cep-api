package com.exemplo.clima.externo;

/** Aceita "01001000" ou "01001-000" e devolve só os 8 dígitos. */
public final class Cep {

    private Cep() {
    }

    public static String normalizar(String valor) {
        String limpo = valor == null ? "" : valor.strip();
        if (!limpo.matches("\\d{5}-?\\d{3}")) {
            throw new IllegalArgumentException("CEP inválido. Use 8 dígitos, por exemplo 01001-000.");
        }
        return limpo.replace("-", "");
    }
}
