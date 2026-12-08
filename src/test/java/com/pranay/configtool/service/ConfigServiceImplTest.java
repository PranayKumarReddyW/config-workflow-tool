package com.pranay.configtool.service;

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
import com.pranay.configtool.service.impl.ConfigServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigServiceImplTest {

    @Mock
    private ConfigRepository configRepository;

    @Mock
    private ConfigAuditLogRepository auditLogRepository;

    @InjectMocks
    private ConfigServiceImpl configService;

    private Config existingConfig;

    @BeforeEach
    void setUp() {
        existingConfig = Config.builder()
                .id(1L)
                .configKey("payment.timeout")
                .configValue("30")
                .environment(Environment.PROD)
                .description("Payment timeout")
                .updatedBy("pranay")
                .active(true)
                .createdAt(LocalDateTime.now().minusMinutes(10))
                .updatedAt(LocalDateTime.now().minusMinutes(10))
                .build();
    }

    @Test
    void createConfig_success_shouldSaveConfigAndAuditLog() {
        ConfigRequest request = ConfigRequest.builder()
                .configKey("payment.timeout")
                .configValue("30")
                .environment(Environment.PROD)
                .description("Payment timeout")
                .updatedBy("pranay")
                .build();

        when(configRepository.existsByConfigKeyAndEnvironmentAndActiveTrue("payment.timeout", Environment.PROD))
                .thenReturn(false);
        when(configRepository.save(any(Config.class))).thenAnswer(invocation -> {
            Config c = invocation.getArgument(0);
            c.setId(1L);
            c.setCreatedAt(LocalDateTime.now());
            c.setUpdatedAt(LocalDateTime.now());
            return c;
        });
        when(auditLogRepository.save(any(ConfigAuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ConfigResponse response = configService.createConfig(request);

        assertNotNull(response);
        assertEquals("payment.timeout", response.getConfigKey());
        assertEquals("30", response.getConfigValue());
        assertEquals(Environment.PROD, response.getEnvironment());

        verify(configRepository).save(any(Config.class));

        ArgumentCaptor<ConfigAuditLog> auditCaptor = ArgumentCaptor.forClass(ConfigAuditLog.class);
        verify(auditLogRepository).save(auditCaptor.capture());
        ConfigAuditLog audit = auditCaptor.getValue();
        assertEquals(ConfigAction.CREATE, audit.getAction());
        assertNull(audit.getOldValue());
        assertEquals("30", audit.getNewValue());
        assertEquals("pranay", audit.getChangedBy());
    }

    @Test
    void createConfig_duplicate_shouldThrowException() {
        ConfigRequest request = ConfigRequest.builder()
                .configKey("payment.timeout")
                .configValue("30")
                .environment(Environment.PROD)
                .updatedBy("pranay")
                .build();

        when(configRepository.existsByConfigKeyAndEnvironmentAndActiveTrue("payment.timeout", Environment.PROD))
                .thenReturn(true);

        DuplicateResourceException ex = assertThrows(DuplicateResourceException.class,
                () -> configService.createConfig(request));

        assertTrue(ex.getMessage().contains("already exists"));
        verify(configRepository, never()).save(any(Config.class));
        verify(auditLogRepository, never()).save(any(ConfigAuditLog.class));
    }

    @Test
    void updateConfig_success_shouldSaveOldAndNewValueInAudit() {
        ConfigUpdateRequest request = ConfigUpdateRequest.builder()
                .environment(Environment.PROD)
                .configValue("60")
                .description("Updated timeout")
                .updatedBy("pranay")
                .build();

        when(configRepository.findByConfigKeyAndEnvironmentAndActiveTrue("payment.timeout", Environment.PROD))
                .thenReturn(Optional.of(existingConfig));
        when(configRepository.save(any(Config.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(auditLogRepository.save(any(ConfigAuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ConfigResponse response = configService.updateConfig("payment.timeout", request);

        assertEquals("60", response.getConfigValue());
        assertEquals("pranay", response.getUpdatedBy());

        ArgumentCaptor<ConfigAuditLog> auditCaptor = ArgumentCaptor.forClass(ConfigAuditLog.class);
        verify(auditLogRepository).save(auditCaptor.capture());
        ConfigAuditLog audit = auditCaptor.getValue();

        assertEquals(ConfigAction.UPDATE, audit.getAction());
        assertEquals("30", audit.getOldValue());
        assertEquals("60", audit.getNewValue());
        assertEquals("payment.timeout", audit.getConfigKey());
        assertEquals(Environment.PROD, audit.getEnvironment());
    }

    @Test
    void getConfig_notFound_shouldThrowException() {
        when(configRepository.findByConfigKeyAndEnvironmentAndActiveTrue("missing.key", Environment.DEV))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> configService.getConfigByKeyAndEnvironment("missing.key", Environment.DEV));
    }
}
