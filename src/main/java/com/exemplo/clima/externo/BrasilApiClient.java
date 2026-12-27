package com.exemplo.clima.externo;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BrasilApiClient {

    private static final String BASE = "https://brasilapi.com.br/api";

    private final RestClient http;

    public BrasilApiClient(RestClient http) {
        this.http = http;
    }

    public Endereco buscarCep(String cep) {
        return http.get()
                .uri(BASE + "/cep/v2/{cep}", cep)
                .retrieve()
                .body(Endereco.class);
    }

    public List<Feriado> buscarFeriados(int ano) {
        Feriado[] feriados = http.get()
                .uri(BASE + "/feriados/v1/{ano}", ano)
                .retrieve()
                .body(Feriado[].class);
        return feriados == null ? List.of() : List.of(feriados);
    }
}
