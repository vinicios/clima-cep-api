package com.exemplo.clima.consulta;

import java.util.List;
import java.util.Optional;

import com.exemplo.clima.externo.Cep;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ConsultaService {

    private final ConsultaRepository repository;
    private final RabbitTemplate rabbit;
    private final String fila;
    private final int maxPendentes;

    public ConsultaService(ConsultaRepository repository, RabbitTemplate rabbit,
                           @Value("${app.fila}") String fila,
                           @Value("${app.max-pendentes}") int maxPendentes) {
        this.repository = repository;
        this.rabbit = rabbit;
        this.fila = fila;
        this.maxPendentes = maxPendentes;
    }

    /** Grava o pedido e só coloca o id na fila. O trabalho pesado fica com o worker. */
    public Consulta solicitar(String cep) {
        String cepLimpo = Cep.normalizar(cep);
        if (repository.countByStatus(StatusConsulta.PENDENTE) >= maxPendentes) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Há muitas consultas na fila. Tente de novo em instantes.");
        }
        Consulta consulta = repository.save(Consulta.nova(cepLimpo));
        try {
            rabbit.convertAndSend(fila, consulta.id());
        } catch (AmqpException e) {
            repository.save(consulta.falhar("Fila indisponível."));
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "A fila está indisponível. Tente de novo em instantes.", e);
        }
        return consulta;
    }

    public Optional<Consulta> buscar(String id) {
        return repository.findById(id);
    }

    public List<Consulta> ultimas() {
        return repository.findTop20ByOrderByCriadaEmDesc();
    }
}
