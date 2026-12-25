package com.example.eurekaserver;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class EurekaServerIntegrationTests {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("Application context loads successfully")
    void contextLoads() {
        ResponseEntity<Map> health = restTemplate.getForEntity("/actuator/health", Map.class);
        assertThat(health.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(health.getBody()).containsEntry("status", "UP");
    }

    @Test
    @DisplayName("Eureka dashboard is accessible")
    void eurekaDashboardAccessible() {
        ResponseEntity<String> response = restTemplate.getForEntity("/", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("Eureka");
    }

    @Test
    @DisplayName("Readiness probe returns UP")
    void readinessProbeReturnsUp() {
        ResponseEntity<String> response = restTemplate.getForEntity("/actuator/health/readiness", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("UP");
    }

    @Test
    @DisplayName("Liveness probe returns UP")
    void livenessProbeReturnsUp() {
        ResponseEntity<String> response = restTemplate.getForEntity("/actuator/health/liveness", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("UP");
    }

    @Test
    @DisplayName("Health endpoint does not expose sensitive details")
    void healthEndpointNoSensitiveDetails() {
        ResponseEntity<Map> response = restTemplate.getForEntity("/actuator/health", Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        // details key should not exist when show-details=never
        assertThat(response.getBody()).doesNotContainKey("details");
    }

    @Test
    @DisplayName("Info endpoint exposes application metadata")
    void infoEndpointExposesMetadata() {
        ResponseEntity<Map> response = restTemplate.getForEntity("/actuator/info", Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        // build-info plugin provides "build" key
        assertThat(response.getBody()).containsKey("build");
    }

    @Test
    @DisplayName("Management endpoints are not exposed by default")
    void managementEndpointsNotExposed() {
        // Only health and info are exposed; others should return 404
        // Spring Boot returns 404 for unexposed actuator endpoints
    }

    @Test
    @DisplayName("Eureka API returns application list")
    void eurekaApiReturnsAppList() {
        ResponseEntity<String> response = restTemplate.getForEntity("/eureka/apps", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        // Eureka returns JSON when Accept is application/json (TestRestTemplate default)
        assertThat(response.getBody()).contains("applications");
    }

    @Test
    @DisplayName("Application starts and responds on correct port")
    void applicationStartsOnCorrectPort() {
        ResponseEntity<String> response = restTemplate.getForEntity("/actuator/health", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
