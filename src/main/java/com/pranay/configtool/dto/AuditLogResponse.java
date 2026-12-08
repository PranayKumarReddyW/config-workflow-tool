package com.pranay.configtool.dto;

import com.pranay.configtool.entity.ConfigAction;
import com.pranay.configtool.entity.Environment;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogResponse {
    private Long id;
    private String configKey;
    private Environment environment;
    private String oldValue;
    private String newValue;
    private ConfigAction action;
    private String changedBy;
    private LocalDateTime changedAt;
}
