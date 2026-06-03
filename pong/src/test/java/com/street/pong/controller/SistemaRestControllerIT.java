package com.street.pong.controller;

import com.street.pong.AbstractIntegrationIT;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Value;
import org.testng.annotations.Test;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

public class SistemaRestControllerIT extends AbstractIntegrationIT {

    @Value("${app.version}")
    private String appVersion;

    @SneakyThrows
    @Test
    public void version() {
        getRequest("/version", getStatus().isOk(), null)
                .andExpect(content().string(appVersion));
    }

    @SneakyThrows
    @Test
    public void health() {
        getRequest("/health", getStatus().isOk(), null)
                .andExpect(content().string("UP"));
    }

    @SneakyThrows
    @Test
    public void errorEndpoint() {
        getRequest("/error", getStatus().isOk(), null)
                .andExpect(content().string("error"));
    }
}
