package com.pranay.configtool.controller;

import com.pranay.configtool.dto.AuditLogResponse;
import com.pranay.configtool.dto.ConfigRequest;
import com.pranay.configtool.dto.ConfigResponse;
import com.pranay.configtool.dto.ConfigUpdateRequest;
import com.pranay.configtool.entity.Environment;
import com.pranay.configtool.service.ConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/configs")
@RequiredArgsConstructor
@Slf4j
public class ConfigController {

    private final ConfigService configService;

    /**
     * Create a new configuration.
     */
    @PostMapping
    public ResponseEntity<ConfigResponse> createConfig(@Valid @RequestBody ConfigRequest request) {
        log.info("API: Create config request received for key={}, env={}", request.getConfigKey(), request.getEnvironment());
        ConfigResponse response = configService.createConfig(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all configurations. Optional filter by environment.
     * Example: GET /api/configs?environment=DEV
     */
    @GetMapping
    public ResponseEntity<List<ConfigResponse>> getAllConfigs(
            @RequestParam(required = false) Environment environment) {
        log.info("API: Get all configs request received. environment={}", environment);
        List<ConfigResponse> responses = configService.getAllConfigs(environment);
        return ResponseEntity.ok(responses);
    }

    /**
     * Get a configuration by key and environment.
     * Example: GET /api/configs/payment.timeout?environment=PROD
     */
    @GetMapping("/{key}")
    public ResponseEntity<ConfigResponse> getConfigByKey(
            @PathVariable String key,
            @RequestParam Environment environment) {
        log.info("API: Get config request received. key={}, env={}", key, environment);
        ConfigResponse response = configService.getConfigByKeyAndEnvironment(key, environment);
        return ResponseEntity.ok(response);
    }

    /**
     * Update a configuration value.
     */
    @PutMapping("/{key}")
    public ResponseEntity<ConfigResponse> updateConfig(
            @PathVariable String key,
            @Valid @RequestBody ConfigUpdateRequest request) {
        log.info("API: Update config request received. key={}, env={}", key, request.getEnvironment());
        ConfigResponse response = configService.updateConfig(key, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Soft delete a configuration.
     * Example: DELETE /api/configs/payment.timeout?environment=PROD&updatedBy=pranay
     */
    @DeleteMapping("/{key}")
    public ResponseEntity<Void> deleteConfig(
            @PathVariable String key,
            @RequestParam Environment environment,
            @RequestParam String updatedBy) {
        log.info("API: Delete config request received. key={}, env={}, by={}", key, environment, updatedBy);
        configService.deleteConfig(key, environment, updatedBy);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get audit history for a configuration key + environment.
     * Example: GET /api/configs/payment.timeout/audit?environment=PROD
     */
    @GetMapping("/{key}/audit")
    public ResponseEntity<List<AuditLogResponse>> getAuditLogs(
            @PathVariable String key,
            @RequestParam Environment environment) {
        log.info("API: Get audit logs request received. key={}, env={}", key, environment);
        List<AuditLogResponse> auditLogs = configService.getAuditLogs(key, environment);
        return ResponseEntity.ok(auditLogs);
    }
}
