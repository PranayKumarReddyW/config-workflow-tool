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
public class ConfigUpdateRequest {

    @NotNull(message = "environment is required (DEV, QA, or PROD)")
    private Environment environment;

    @NotBlank(message = "configValue is required")
    @Size(max = 1000, message = "configValue must be at most 1000 characters")
    private String configValue;

    @Size(max = 500, message = "description must be at most 500 characters")
    private String description;

    @NotBlank(message = "updatedBy is required")
    @Size(max = 100, message = "updatedBy must be at most 100 characters")
    private String updatedBy;
}
