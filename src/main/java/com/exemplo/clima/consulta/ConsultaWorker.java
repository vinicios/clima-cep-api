package com.exemplo.clima.consulta;

import com.exemplo.clima.externo.BrasilApiClient;
import com.exemplo.clima.externo.Clima;
import com.exemplo.clima.externo.Endereco;
import com.exemplo.clima.externo.OpenMeteoClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

@Component
public class ConsultaWorker {

    private static final Logger log = LoggerFactory.getLogger(ConsultaWorker.class);

    private final ConsultaRepository repository;
    private final BrasilApiClient brasilApi;
    private final OpenMeteoClient openMeteo;

    public ConsultaWorker(ConsultaRepository repository, BrasilApiClient brasilApi, OpenMeteoClient openMeteo) {
        this.repository = repository;
        this.brasilApi = brasilApi;
        this.openMeteo = openMeteo;
    }

    @RabbitListener(queues = "${app.fila}")
    public void processar(String id) {
        Consulta consulta = repository.findById(id).orElse(null);
        // O RabbitMQ pode entregar a mesma mensagem duas vezes
        if (consulta == null || consulta.status() != StatusConsulta.PENDENTE) {
            return;
        }
        Consulta resultado = consultar(consulta);
        repository.save(resultado);
        log.info("Consulta {} finalizada: {}", id, resultado.status());
    }

    private Consulta consultar(Consulta consulta) {
        try {
            Endereco endereco = brasilApi.buscarCep(consulta.cep());
            Clima clima = openMeteo.buscarClima(endereco.city(), endereco.state());
            return consulta.concluir(endereco, clima);
        } catch (HttpClientErrorException.NotFound e) {
            return consulta.falhar("CEP não encontrado.");
        } catch (RestClientException e) {
            log.warn("API externa falhou na consulta {}", consulta.id(), e);
            return consulta.falhar("Uma API externa não respondeu.");
        } catch (IllegalStateException e) {
            return consulta.falhar(e.getMessage());
        } catch (RuntimeException e) {
            log.error("Erro inesperado na consulta {}", consulta.id(), e);
            return consulta.falhar("Erro inesperado.");
        }
    }
}
