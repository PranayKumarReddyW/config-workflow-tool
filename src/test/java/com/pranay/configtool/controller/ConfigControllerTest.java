package com.pranay.configtool.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pranay.configtool.dto.ConfigRequest;
import com.pranay.configtool.dto.ConfigResponse;
import com.pranay.configtool.entity.Environment;
import com.pranay.configtool.service.ConfigService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ConfigController.class)
class ConfigControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ConfigService configService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createConfig_validRequest_shouldReturn201() throws Exception {
        ConfigRequest request = ConfigRequest.builder()
                .configKey("payment.timeout")
                .configValue("30")
                .environment(Environment.PROD)
                .description("Payment timeout")
                .updatedBy("pranay")
                .build();

        ConfigResponse response = ConfigResponse.builder()
                .id(1L)
                .configKey("payment.timeout")
                .configValue("30")
                .environment(Environment.PROD)
                .description("Payment timeout")
                .updatedBy("pranay")
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(configService.createConfig(any(ConfigRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/configs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.configKey").value("payment.timeout"))
                .andExpect(jsonPath("$.configValue").value("30"))
                .andExpect(jsonPath("$.environment").value("PROD"));
    }

    @Test
    void createConfig_missingValue_shouldReturn400() throws Exception {
        ConfigRequest request = ConfigRequest.builder()
                .configKey("payment.timeout")
                .configValue("")
                .environment(Environment.PROD)
                .updatedBy("pranay")
                .build();

        mockMvc.perform(post("/api/configs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }
}
