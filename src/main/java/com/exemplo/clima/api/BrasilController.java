package com.exemplo.clima.api;

import java.util.List;

import com.exemplo.clima.externo.BrasilApiClient;
import com.exemplo.clima.externo.Cep;
import com.exemplo.clima.externo.Endereco;
import com.exemplo.clima.externo.Feriado;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Consultas diretas, sem fila e sem banco. */
@RestController
@RequestMapping("/api")
class BrasilController {

    private final BrasilApiClient brasilApi;

    BrasilController(BrasilApiClient brasilApi) {
        this.brasilApi = brasilApi;
    }

    @GetMapping("/cep/{cep}")
    Endereco cep(@PathVariable("cep") String cep) {
        return brasilApi.buscarCep(Cep.normalizar(cep));
    }

    @GetMapping("/feriados/{ano}")
    List<Feriado> feriados(@PathVariable("ano") int ano) {
        if (ano < 1900 || ano > 2199) {
            throw new IllegalArgumentException("Ano inválido. Use um ano entre 1900 e 2199.");
        }
        return brasilApi.buscarFeriados(ano);
    }
}
