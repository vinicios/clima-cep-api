package com.exemplo.clima.externo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Feriado(String date, String name, String type) {
}
