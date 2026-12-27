package com.exemplo.clima.consulta;

import java.time.Instant;
import java.util.UUID;

import com.exemplo.clima.externo.Clima;
import com.exemplo.clima.externo.Endereco;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("consultas")
public record Consulta(
        @Id String id,
        String cep,
        StatusConsulta status,
        Endereco endereco,
        Clima clima,
        String erro,
        Instant criadaEm,
        Instant finalizadaEm) {

    static Consulta nova(String cep) {
        return new Consulta(UUID.randomUUID().toString(), cep, StatusConsulta.PENDENTE,
                null, null, null, Instant.now(), null);
    }

    Consulta concluir(Endereco endereco, Clima clima) {
        return new Consulta(id, cep, StatusConsulta.CONCLUIDA, endereco, clima, null, criadaEm, Instant.now());
    }

    Consulta falhar(String motivo) {
        return new Consulta(id, cep, StatusConsulta.ERRO, endereco, clima, motivo, criadaEm, Instant.now());
    }
}
