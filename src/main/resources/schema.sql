CREATE DATABASE IF NOT EXISTS config_db;
USE config_db;

CREATE TABLE IF NOT EXISTS configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(150) NOT NULL,
    config_value VARCHAR(1000) NOT NULL,
    environment VARCHAR(20) NOT NULL,
    description VARCHAR(500),
    updated_by VARCHAR(100) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_config_key_env UNIQUE (config_key, environment)
);

CREATE TABLE IF NOT EXISTS config_audit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(150) NOT NULL,
    environment VARCHAR(20) NOT NULL,
    old_value VARCHAR(1000),
    new_value VARCHAR(1000),
    action VARCHAR(20) NOT NULL,
    changed_by VARCHAR(100) NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_configs_env ON configs(environment);
CREATE INDEX idx_audit_key_env ON config_audit_log(config_key, environment);
