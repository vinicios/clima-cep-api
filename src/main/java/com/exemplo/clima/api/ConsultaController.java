package com.exemplo.clima.api;

import java.net.URI;
import java.util.List;

import com.exemplo.clima.consulta.Consulta;
import com.exemplo.clima.consulta.ConsultaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/consultas")
class ConsultaController {

    private final ConsultaService service;

    ConsultaController(ConsultaService service) {
        this.service = service;
    }

    record NovaConsulta(String cep) {
    }

    /** 202 Accepted: o pedido foi aceito, mas ainda será processado pela fila. */
    @PostMapping
    ResponseEntity<Consulta> criar(@RequestBody NovaConsulta pedido) {
        Consulta consulta = service.solicitar(pedido.cep());
        return ResponseEntity.accepted()
                .location(URI.create("/api/consultas/" + consulta.id()))
                .body(consulta);
    }

    @GetMapping
    List<Consulta> ultimas() {
        return service.ultimas();
    }

    @GetMapping("/{id}")
    Consulta buscar(@PathVariable("id") String id) {
        return service.buscar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada."));
    }
}
