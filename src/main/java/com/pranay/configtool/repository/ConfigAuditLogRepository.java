package com.pranay.configtool.repository;

import com.pranay.configtool.entity.ConfigAuditLog;
import com.pranay.configtool.entity.Environment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConfigAuditLogRepository extends JpaRepository<ConfigAuditLog, Long> {

    List<ConfigAuditLog> findByConfigKeyAndEnvironmentOrderByChangedAtDesc(String configKey, Environment environment);
}
