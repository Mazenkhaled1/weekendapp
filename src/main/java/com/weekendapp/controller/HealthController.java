package com.weekendapp.controller;

import com.weekendapp.config.PodInfo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/health")
public class HealthController {

    private final PodInfo podInfo;
    private final DataSource dataSource;

    public HealthController(PodInfo podInfo, DataSource dataSource) {
        this.podInfo = podInfo;
        this.dataSource = dataSource;
    }

    /** Liveness: the process is up and able to answer requests. */
    @GetMapping("/live")
    public Map<String, Object> live() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("podId", podInfo.getPodId());
        return body;
    }

    /** Readiness: the app can serve traffic, i.e. the database is reachable. */
    @GetMapping("/ready")
    public ResponseEntity<Map<String, Object>> ready() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("podId", podInfo.getPodId());
        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(2)) {
                body.put("status", "UP");
                body.put("database", "UP");
                return ResponseEntity.ok(body);
            }
        } catch (Exception ignored) {
            // fall through to DOWN
        }
        body.put("status", "DOWN");
        body.put("database", "DOWN");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }
}
