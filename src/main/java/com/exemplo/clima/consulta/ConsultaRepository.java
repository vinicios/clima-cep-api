package com.exemplo.clima.consulta;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ConsultaRepository extends MongoRepository<Consulta, String> {

    List<Consulta> findTop20ByOrderByCriadaEmDesc();

    long countByStatus(StatusConsulta status);
}
