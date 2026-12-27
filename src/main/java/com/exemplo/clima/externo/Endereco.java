package com.exemplo.clima.externo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Endereco(String cep, String state, String city, String neighborhood, String street) {
}
