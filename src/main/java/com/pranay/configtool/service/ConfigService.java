package com.pranay.configtool.service;

import com.pranay.configtool.dto.AuditLogResponse;
import com.pranay.configtool.dto.ConfigRequest;
import com.pranay.configtool.dto.ConfigResponse;
import com.pranay.configtool.dto.ConfigUpdateRequest;
import com.pranay.configtool.entity.Environment;

import java.util.List;

public interface ConfigService {

    ConfigResponse createConfig(ConfigRequest request);

    ConfigResponse getConfigByKeyAndEnvironment(String key, Environment environment);

    List<ConfigResponse> getAllConfigs(Environment environment);

    ConfigResponse updateConfig(String key, ConfigUpdateRequest request);

    void deleteConfig(String key, Environment environment, String updatedBy);

    List<AuditLogResponse> getAuditLogs(String key, Environment environment);
}
