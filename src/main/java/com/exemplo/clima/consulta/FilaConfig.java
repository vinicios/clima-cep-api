package com.exemplo.clima.consulta;

import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class FilaConfig {

    /** Durável: a fila continua existindo se o RabbitMQ reiniciar. */
    @Bean
    Queue filaConsultas(@Value("${app.fila}") String nome) {
        return new Queue(nome, true);
    }
}
