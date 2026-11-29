package com.aegis.gateway;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;

@RestController
public class GatewayInfoController {

    @GetMapping("/")
    public Map<String, Object> gatewayHome() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("service", "Aegis API Gateway");
        payload.put("status", "online");
        payload.put("message", "Use the protected service endpoints through the gateway.");
        payload.put("endpoints", Map.of(
                "auth", "/auth",
                "incidents", "/incidents",
                "resources", "/resources",
                "responses", "/responses"
        ));
        payload.put("documentation", "See the repository README for sample requests.");
        return payload;
    }

    @GetMapping("/error")
    public Map<String, Object> gatewayError(ServerWebExchange exchange) {
        int status = exchange.getResponse().getStatusCode() != null
                ? exchange.getResponse().getStatusCode().value()
                : HttpStatus.NOT_FOUND.value();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("error", HttpStatus.valueOf(status).getReasonPhrase());
        payload.put("status", status);
        payload.put("message", "The requested endpoint does not exist. Use the gateway root for available routes.");
        return payload;
    }
}
