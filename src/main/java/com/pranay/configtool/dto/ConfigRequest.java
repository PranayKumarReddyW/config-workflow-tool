package com.pranay.configtool.dto;

import com.pranay.configtool.entity.Environment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfigRequest {

    @NotBlank(message = "configKey is required")
    @Size(max = 150, message = "configKey must be at most 150 characters")
    private String configKey;

    @NotBlank(message = "configValue is required")
    @Size(max = 1000, message = "configValue must be at most 1000 characters")
    private String configValue;

    @NotNull(message = "environment is required (DEV, QA, or PROD)")
    private Environment environment;

    @Size(max = 500, message = "description must be at most 500 characters")
    private String description;

    @NotBlank(message = "updatedBy is required")
    @Size(max = 100, message = "updatedBy must be at most 100 characters")
    private String updatedBy;
}
