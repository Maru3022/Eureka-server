package com.example.eurekaserver;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class EurekaConfigurationTests {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("Eureka server bean is configured")
    void eurekaServerBeanConfigured() {
        boolean hasEnableEurekaServer = context.getBeansWithAnnotation(
                org.springframework.cloud.netflix.eureka.server.EnableEurekaServer.class
        ).size() > 0;
        assertThat(hasEnableEurekaServer).isTrue();
    }

    @Test
    @DisplayName("Actuator health and info endpoints are available")
    void actuatorEndpointsAvailable() {
        ResponseEntity<Map> health = restTemplate.getForEntity("/actuator/health", Map.class);
        assertThat(health.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(health.getBody()).containsKey("status");

        ResponseEntity<Map> info = restTemplate.getForEntity("/actuator/info", Map.class);
        assertThat(info.getStatusCode()).isEqualTo(HttpStatus.OK);
        // build-info plugin provides "build" key; app info from application.yml
        assertThat(info.getBody()).containsKey("build");
    }

    @Test
    @DisplayName("Application name is eureka-server")
    void applicationNameIsEurekaServer() {
        String appName = context.getEnvironment().getProperty("spring.application.name");
        assertThat(appName).isEqualTo("eureka-server");
    }

    @Test
    @DisplayName("Liveness and readiness probes are enabled")
    void probesEnabled() {
        ResponseEntity<String> liveness = restTemplate.getForEntity(
                "/actuator/health/liveness", String.class);
        assertThat(liveness.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<String> readiness = restTemplate.getForEntity(
                "/actuator/health/readiness", String.class);
        assertThat(readiness.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
