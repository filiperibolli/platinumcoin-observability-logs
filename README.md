# platinumcoin-observability-log — Logs Distribuídos com ELK

> **Objetivo**
>
> **Problema**: precisamos **rastrear uma requisição ponta a ponta** entre microsserviços e localizar incidentes rapidamente apenas com **logs**.
>
> **Stack**: **Elasticsearch + Logstash + Kibana (ELK)**, logs **JSON** padronizados e correlação via **`x-correlation-id`**.
>
> **Caso de uso**: **Serviço A (platinumcoin-router) → Serviço B (platinumcoin-observability-log)**. O A recebe a chamada do cliente, propaga `x-correlation-id` e chama o B; ambos logam em JSON no Logstash, que indexa no Elasticsearch; investigamos no Kibana filtrando pelo `correlationId`.
>
> **Benefícios**: troubleshooting mais rápido (MTTR menor), **correlação simples** entre serviços, busca eficiente, padronização de logs, base para ampliar para métricas/traces depois.
>
> >
> **Suba esse servico local e o docker-file "docker-compose up -d"**
> 
> **Aguarde os servicos subirem antes de testar com a collection disponibilizada**
> >
> **Confira tambem nosso repositorio de observabilidade relacionado a metricas : https://github.com/filiperibolli/platinumcoin-observability-metrics**
---

## 1. Visão geral

O **platinumcoin-observability-log** é um microsserviço Java (Spring Boot) que recebe chamadas do **https://github.com/filiperibolli/platinumcoin-observability-logs-router** e **envia logs estruturados (JSON)** para o **Logstash**, que por sua vez indexa no **Elasticsearch**. No **Kibana**, investigamos fluxos completos usando o `correlationId`.

Este repositório foca em **logs distribuídos** (sem UI de trace). A correlação é garantida pelo header **`x-correlation-id`**.

![Chamada](./logstash/evidencias/chamada.png)
![Router no kibana](./logstash/evidencias/log_router.png)
![Reciver no kibana](./logstash/evidencias/log_reciver.png)

---

## 2. Arquitetura e fluxo

```
Cliente → Serviço A (platinumcoin-router) ──(x-correlation-id)──▶ Serviço B (platinumcoin-observability-log)
           │                                                │
           └────────────────── Logs JSON ──────────────────▶ Logstash → Elasticsearch → Kibana
```

* **Serviço A (platinumcoin-router)**: gera/preserva `x-correlation-id` e propaga para o B.
* **Serviço B (platinumcoin-observability-log)**: lê `x-correlation-id` do header, coloca no MDC e loga em **JSON**.
* **Logstash**: input TCP (JSON), normalização opcional, output Elasticsearch.
* **Kibana**: Data View `app-logs-*`, buscas por `correlationId`.

---

## 3. Stack técnica

* **Java 17**, **Spring Boot 3**
* **Logback** com **`logstash-logback-encoder`** (saída JSON)
* **ELK** (Elastic 8 com segurança desabilitada no ambiente local de estudo)
* Propagação de correlação via **HTTP header `x-correlation-id`**

---

## 4. Observabilidade no Kibana

Crie um **Data View** `app-logs-*` (time field `@timestamp`). Exemplos de busca (KQL):

* Tudo do B: `service.name: "platinumcoin-observability-log"`
* Por correlação: `correlationId: "<valor>"`
* Só erros do B: `service.name:"service-b" and level:"ERROR"`
* Mensagem contém “order”: `message: "*order*"`

Campos mínimos nos logs:

* `@timestamp`, `level`, `message`, `service.name`, `service.environment`, `correlationId`, `http.method?`, `http.route?`, `http.status_code?`, `error.stack?`.

---

## 5. Próximos passos

* Validar **schema de log** corporativo e versionamento.
* Adicionar **campos de negócio** (ex.: `order_id` mascarado) e **normas de privacidade**.
* Provisionar Data View, buscas e dashboards via **API do Kibana** (infra como código).
* Evolução opcional: métricas (Prometheus/Grafana) e/ou tracing (OpenTelemetry + Tempo/Jaeger).

---

## 6. Estrutura sugerida de pacotes (Clean)

```
com.suaorg.platinumcoin.observabilitylog
 ├─ application    # casos de uso/orquestração
 ├─ domain         # entidades e regras
 ├─ infrastructure # config (logback, security), http client/servers
 └─ interfaces     # controllers/DTOs
```

---

## 7. Licença

Uso interno para estudo e validação de observabilidade.
