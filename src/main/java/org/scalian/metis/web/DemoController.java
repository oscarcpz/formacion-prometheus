package org.scalian.metis.web;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DemoController {

    @Timed(value = "endpoint.hello.time", description = "Tiempo de ejecución del endpoint /api/hello")
    @Counted(value = "endpoint.hello.count", description = "Número de llamadas a /api/hello")
    @GetMapping("/hello")
    public Map<String, String> hello() {
        return Map.of("message", "Hola mundo");
    }

    @Timed(value = "endpoint.time.time", description = "Tiempo de ejecución del endpoint /api/time")
    @Counted(value = "endpoint.time.count", description = "Número de llamadas a /api/time")
    @GetMapping("/time")
    public Map<String, String> time() {
        String now = OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        return Map.of("now", now);
    }
}
