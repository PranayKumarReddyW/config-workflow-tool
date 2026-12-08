package com.pranay.configtool.service.impl;

import com.pranay.configtool.dto.AuditLogResponse;
import com.pranay.configtool.dto.ConfigRequest;
import com.pranay.configtool.dto.ConfigResponse;
import com.pranay.configtool.dto.ConfigUpdateRequest;
import com.pranay.configtool.entity.Config;
import com.pranay.configtool.entity.ConfigAction;
import com.pranay.configtool.entity.ConfigAuditLog;
import com.pranay.configtool.entity.Environment;
import com.pranay.configtool.exception.DuplicateResourceException;
import com.pranay.configtool.exception.ResourceNotFoundException;
import com.pranay.configtool.repository.ConfigAuditLogRepository;
import com.pranay.configtool.repository.ConfigRepository;
import com.pranay.configtool.service.ConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConfigServiceImpl implements ConfigService {

    private final ConfigRepository configRepository;
    private final ConfigAuditLogRepository auditLogRepository;

    @Override
    @Transactional
    public ConfigResponse createConfig(ConfigRequest request) {
        log.info("Creating config. key={}, env={}, by={}",
                request.getConfigKey(), request.getEnvironment(), request.getUpdatedBy());

        if (configRepository.existsByConfigKeyAndEnvironmentAndActiveTrue(request.getConfigKey(), request.getEnvironment())) {
            throw new DuplicateResourceException(
                    "Config already exists for key '" + request.getConfigKey() +
                            "' and environment '" + request.getEnvironment() + "'");
        }

        Config config = Config.builder()
                .configKey(request.getConfigKey().trim())
                .configValue(request.getConfigValue().trim())
                .environment(request.getEnvironment())
                .description(request.getDescription())
                .updatedBy(request.getUpdatedBy().trim())
                .active(true)
                .build();

        Config saved = configRepository.save(config);

        saveAuditLog(saved.getConfigKey(), saved.getEnvironment(), null, saved.getConfigValue(),
                ConfigAction.CREATE, saved.getUpdatedBy());

        log.info("Config created successfully. id={}, key={}, env={}", saved.getId(), saved.getConfigKey(), saved.getEnvironment());
        return toConfigResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ConfigResponse getConfigByKeyAndEnvironment(String key, Environment environment) {
        log.debug("Fetching config. key={}, env={}", key, environment);
        Config config = findActiveConfigOrThrow(key, environment);
        return toConfigResponse(config);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConfigResponse> getAllConfigs(Environment environment) {
        log.debug("Fetching configs. envFilter={}", environment);
        List<Config> configs = (environment == null)
                ? configRepository.findByActiveTrueOrderByUpdatedAtDesc()
                : configRepository.findByEnvironmentAndActiveTrueOrderByUpdatedAtDesc(environment);

        return configs.stream().map(this::toConfigResponse).toList();
    }

    @Override
    @Transactional
    public ConfigResponse updateConfig(String key, ConfigUpdateRequest request) {
        log.info("Updating config. key={}, env={}, by={}", key, request.getEnvironment(), request.getUpdatedBy());

        Config existing = findActiveConfigOrThrow(key, request.getEnvironment());
        String oldValue = existing.getConfigValue();
        String newValue = request.getConfigValue().trim();

        existing.setConfigValue(newValue);
        existing.setDescription(request.getDescription());
        existing.setUpdatedBy(request.getUpdatedBy().trim());

        Config updated = configRepository.save(existing);

        saveAuditLog(updated.getConfigKey(), updated.getEnvironment(), oldValue, newValue,
                ConfigAction.UPDATE, updated.getUpdatedBy());

        log.info("Config updated successfully. key={}, env={}, oldValue={}, newValue={}",
                key, request.getEnvironment(), oldValue, newValue);
        return toConfigResponse(updated);
    }

    @Override
    @Transactional
    public void deleteConfig(String key, Environment environment, String updatedBy) {
        log.info("Deleting (soft) config. key={}, env={}, by={}", key, environment, updatedBy);

        Config existing = findActiveConfigOrThrow(key, environment);
        String oldValue = existing.getConfigValue();

        existing.setActive(false);
        existing.setUpdatedBy(updatedBy != null ? updatedBy.trim() : "system");
        configRepository.save(existing);

        saveAuditLog(existing.getConfigKey(), existing.getEnvironment(), oldValue, null,
                ConfigAction.DELETE, existing.getUpdatedBy());

        log.info("Config soft-deleted successfully. key={}, env={}", key, environment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLogResponse> getAuditLogs(String key, Environment environment) {
        log.debug("Fetching audit logs. key={}, env={}", key, environment);

        List<ConfigAuditLog> logs = auditLogRepository
                .findByConfigKeyAndEnvironmentOrderByChangedAtDesc(key, environment);

        if (logs.isEmpty()) {
            boolean activeExists = configRepository.existsByConfigKeyAndEnvironmentAndActiveTrue(key, environment);
            if (!activeExists) {
                throw new ResourceNotFoundException(
                        "No config/audit history found for key '" + key + "' and environment '" + environment + "'");
            }
        }

        return logs.stream().map(this::toAuditResponse).toList();
    }

    private Config findActiveConfigOrThrow(String key, Environment environment) {
        return configRepository.findByConfigKeyAndEnvironmentAndActiveTrue(key, environment)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Config not found for key '" + key + "' and environment '" + environment + "'"));
    }

    private void saveAuditLog(String key, Environment environment, String oldValue, String newValue,
                              ConfigAction action, String changedBy) {
        ConfigAuditLog auditLog = ConfigAuditLog.builder()
                .configKey(key)
                .environment(environment)
                .oldValue(oldValue)
                .newValue(newValue)
                .action(action)
                .changedBy(changedBy)
                .build();
        auditLogRepository.save(auditLog);
        log.debug("Audit log saved. key={}, env={}, action={}", key, environment, action);
    }

    private ConfigResponse toConfigResponse(Config config) {
        return ConfigResponse.builder()
                .id(config.getId())
                .configKey(config.getConfigKey())
                .configValue(config.getConfigValue())
                .environment(config.getEnvironment())
                .description(config.getDescription())
                .updatedBy(config.getUpdatedBy())
                .active(config.getActive())
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                .build();
    }

    private AuditLogResponse toAuditResponse(ConfigAuditLog logEntry) {
        return AuditLogResponse.builder()
                .id(logEntry.getId())
                .configKey(logEntry.getConfigKey())
                .environment(logEntry.getEnvironment())
                .oldValue(logEntry.getOldValue())
                .newValue(logEntry.getNewValue())
                .action(logEntry.getAction())
                .changedBy(logEntry.getChangedBy())
                .changedAt(logEntry.getChangedAt())
                .build();
    }
}
