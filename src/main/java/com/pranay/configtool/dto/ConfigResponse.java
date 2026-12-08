package com.pranay.configtool.dto;

import com.pranay.configtool.entity.Environment;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfigResponse {
    private Long id;
    private String configKey;
    private String configValue;
    private Environment environment;
    private String description;
    private String updatedBy;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
