package com.pranay.configtool.repository;

import com.pranay.configtool.entity.Config;
import com.pranay.configtool.entity.Environment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConfigRepository extends JpaRepository<Config, Long> {

    Optional<Config> findByConfigKeyAndEnvironmentAndActiveTrue(String configKey, Environment environment);

    boolean existsByConfigKeyAndEnvironmentAndActiveTrue(String configKey, Environment environment);

    List<Config> findByActiveTrueOrderByUpdatedAtDesc();

    List<Config> findByEnvironmentAndActiveTrueOrderByUpdatedAtDesc(Environment environment);
}
