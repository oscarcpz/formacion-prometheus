# Metis

Proyecto de ejemplo en **Java {"${java.version}"}** con **Spring Boot 3** que expone dos endpoints REST y métricas para **Prometheus** usando **Actuator + Micrometer**.

Metis - Titán de la sabiduría y el consejo prudente

## Endpoints REST
- `GET /api/hello` → devuelve `{"message":"Hola mundo"}`
- `GET /api/time`  → devuelve la hora actual en ISO 8601

Ambos endpoints están **monitorizados** con anotaciones `@Timed` y `@Counted` para medir **latencia** y **número de llamadas**.

## Métricas expuestas
- `GET /actuator/health`
- `GET /actuator/prometheus` → métricas en formato Prometheus (incluye por defecto uso de **memoria**, **CPU** del proceso, **uptime**, hilos, GC, etc.).
- `GET /actuator/metrics` → catálogo de métricas en JSON.
- Ejemplos de nombres de métricas útiles:
    - `jvm_memory_used_bytes`
    - `process_cpu_usage`
    - `process_uptime_seconds`
    - `http_server_requests_seconds_*` (latencias de endpoints)
    - `endpoint_hello_count`, `endpoint_time_count` (definidas en el código)

> Spring Boot 3 auto‑configura *binders* de JVM, sistema y proceso; por eso ya aparecen CPU, memoria y *uptime* sin configuración adicional.

## Cómo ejecutar

### Requisitos
- **Java 17** (o superior compatible con tu JDK)
- **Maven 3.9+**

### Lanzar
```bash
mvn spring-boot:run
# o
mvn -DskipTests package && java -jar target/metis-1.0-SNAPSHOT.jar
```

### Probar
```bash
# Endpoints de negocio
curl http://localhost:8080/api/hello
curl http://localhost:8080/api/time

# Métricas Prometheus
curl http://localhost:8080/actuator/prometheus | head -n 50
```

## Docker (opcional)
Construir imagen con Spring Boot Buildpacks:
```bash
mvn spring-boot:build-image -DskipTests
docker run --rm -p 8080:8080 metis:1.0-SNAPSHOT
```

## Configuración Actuator
Las propiedades relevantes están en `src/main/resources/application.yml`:
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
```

## Integración con Prometheus
Ejemplo de *scrape config* en `prometheus.yml`:
```yaml
scrape_configs:
  - job_name: 'metis'
    static_configs:
      - targets: ['host.docker.internal:8080']  # o 'localhost:8080'
    metrics_path: /actuator/prometheus
```

## Arquitectura completa

### Prometheus

- Imagen: prom/prometheus:latest
- Monta ./prometheus/prometheus.yml
- Retención local corta 1h (ya que el principal almacenamiento será VictoriaMetrics)
- Scrapea la app en app:8080 con metrics_path: /actuator/prometheus
- Puerto: 9090:9090

### VictoriaMetrics

- Imagen: victoriametrics/victoria-metrics:latest
- Datos en volumen vm_data
- Puerto: 8428:8428 (UI en http://localhost:8428/vmui)

### Grafana

- Servicio en http://localhost:3000
> Usuario: admin · Password: admin (cámbialo luego).

- Datasource VictoriaMetrics (tipo Prometheus) → http://victoria:8428
- Dashboard “Java Metis – JVM & HTTP” en la carpeta Observability con:
  - Uptime (hours) → process_uptime_seconds / 3600
  - CPU (process) → process_cpu_usage
  - JVM Memory Used → sum by(area)(jvm_memory_used_bytes)
  - HTTP Request Rate → rate(http_server_requests_seconds_count[1m])
  - HTTP Request Duration p95 → histogram_quantile(0.95, sum by (le,uri,method)(rate(http_server_requests_seconds_bucket[5m])))
  - Custom Counters → endpoint_hello_count, endpoint_time_count

### Ejecutar

~~~
$ docker compose up -d
~~~

### Comprobar

- App: http://localhost:8080/api/hello y /api/time
- Prometheus: http://localhost:9090
- VictoriaMetrics UI: http://localhost:8428/vmui
- Grafana: http://localhost:3000
- Loki: curl http://localhost:3100/loki/api/v1/status/buildinfo
