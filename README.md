# Clima por CEP

API de estudo em Spring Boot com MongoDB, RabbitMQ e duas APIs públicas: [BrasilAPI](https://brasilapi.com.br) e [Open-Meteo](https://open-meteo.com).

```
POST /api/consultas → MongoDB (PENDENTE) → RabbitMQ → worker → BrasilAPI + Open-Meteo → MongoDB (CONCLUIDA)
```

## Endpoints

| Método | Caminho | O que faz |
| --- | --- | --- |
| GET | `/` | Página para testar pelo navegador |
| POST | `/api/consultas` | Cria uma consulta: `{"cep": "01001-000"}`. Responde 202 |
| GET | `/api/consultas/{id}` | Mostra o andamento ou o resultado |
| GET | `/api/consultas` | Lista as 20 últimas |
| GET | `/api/cep/{cep}` | Endereço direto da BrasilAPI |
| GET | `/api/feriados/{ano}` | Feriados nacionais |
| GET | `/actuator/health` | Saúde da aplicação |

## Rodar no PC

Precisa de Java 21 e Docker.

```bash
docker compose -f compose.local.yaml up -d
./gradlew bootRun
```

No PowerShell, use `.\gradlew.bat bootRun`. A página abre em http://localhost:8080 e o painel do RabbitMQ em http://localhost:15672 (usuário `app`, senha `local`).

## Publicar no Coolify

1. No projeto, clique em **New Resource** e escolha **Public Repository**.
2. Cole a URL do repositório e escolha o build pack **Docker Compose**, com o arquivo `/docker-compose.yaml`.
3. No serviço `api`, configure o domínio com a porta interna `8080`. Não coloque domínio em `mongo` nem em `rabbitmq`.
4. Clique em **Deploy**.

O Coolify gera as senhas `SERVICE_PASSWORD_MONGO` e `SERVICE_PASSWORD_RABBIT`. Se elas aparecerem vazias em **Environment Variables**, preencha as duas só com letras e números antes do primeiro deploy.

A senha do MongoDB só é aplicada quando o volume é criado. Trocar a variável depois não muda a senha do banco.

## Limites

É um projeto de estudo: não tem login, e qualquer visitante vê os CEPs consultados. O uso gratuito da Open-Meteo é para fins não comerciais.
