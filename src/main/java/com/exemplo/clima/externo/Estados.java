package com.exemplo.clima.externo;

import java.text.Normalizer;
import java.util.Map;

/** A BrasilAPI devolve a sigla (SC) e a Open-Meteo, o nome do estado (Santa Catarina). */
final class Estados {

    private static final Map<String, String> NOMES = Map.ofEntries(
            Map.entry("AC", "Acre"), Map.entry("AL", "Alagoas"), Map.entry("AP", "Amapá"),
            Map.entry("AM", "Amazonas"), Map.entry("BA", "Bahia"), Map.entry("CE", "Ceará"),
            Map.entry("DF", "Distrito Federal"), Map.entry("ES", "Espírito Santo"), Map.entry("GO", "Goiás"),
            Map.entry("MA", "Maranhão"), Map.entry("MT", "Mato Grosso"), Map.entry("MS", "Mato Grosso do Sul"),
            Map.entry("MG", "Minas Gerais"), Map.entry("PA", "Pará"), Map.entry("PB", "Paraíba"),
            Map.entry("PR", "Paraná"), Map.entry("PE", "Pernambuco"), Map.entry("PI", "Piauí"),
            Map.entry("RJ", "Rio de Janeiro"), Map.entry("RN", "Rio Grande do Norte"),
            Map.entry("RS", "Rio Grande do Sul"), Map.entry("RO", "Rondônia"), Map.entry("RR", "Roraima"),
            Map.entry("SC", "Santa Catarina"), Map.entry("SP", "São Paulo"), Map.entry("SE", "Sergipe"),
            Map.entry("TO", "Tocantins"));

    private Estados() {
    }

    static boolean mesmoEstado(String sigla, String nome) {
        String esperado = NOMES.get(sigla);
        return esperado != null && nome != null && semAcento(esperado).equals(semAcento(nome));
    }

    private static String semAcento(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }
}
