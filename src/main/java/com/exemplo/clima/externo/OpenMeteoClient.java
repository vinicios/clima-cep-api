package com.exemplo.clima.externo;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OpenMeteoClient {

    private static final String BUSCA = "https://geocoding-api.open-meteo.com/v1/search"
            + "?name={nome}&count=20&language=pt&format=json&countryCode=BR";
    private static final String PREVISAO = "https://api.open-meteo.com/v1/forecast"
            + "?latitude={lat}&longitude={lon}"
            + "&current=temperature_2m,relative_humidity_2m,wind_speed_10m&timezone=America/Sao_Paulo";

    private final RestClient http;

    public OpenMeteoClient(RestClient http) {
        this.http = http;
    }

    public Clima buscarClima(String cidade, String uf) {
        Local local = localizar(cidade, uf);
        Previsao previsao = http.get()
                .uri(PREVISAO, local.latitude(), local.longitude())
                .retrieve()
                .body(Previsao.class);
        if (previsao == null || previsao.current() == null) {
            throw new IllegalStateException("A Open-Meteo não devolveu o clima de " + cidade + ".");
        }
        Atual atual = previsao.current();
        return new Clima(atual.temperatura(), (int) Math.round(atual.umidade()), atual.vento(), atual.time());
    }

    /** Várias cidades têm o mesmo nome no Brasil, por isso o estado precisa bater. */
    private Local localizar(String cidade, String uf) {
        Busca busca = http.get().uri(BUSCA, cidade).retrieve().body(Busca.class);
        List<Local> locais = busca == null || busca.results() == null ? List.of() : busca.results();
        return locais.stream()
                .filter(local -> Estados.mesmoEstado(uf, local.admin1()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Cidade não encontrada na Open-Meteo: " + cidade + "/" + uf + "."));
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Busca(List<Local> results) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Local(String name, double latitude, double longitude, String admin1) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Previsao(Atual current) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Atual(String time,
                 @JsonProperty("temperature_2m") double temperatura,
                 @JsonProperty("relative_humidity_2m") double umidade,
                 @JsonProperty("wind_speed_10m") double vento) {
    }
}
