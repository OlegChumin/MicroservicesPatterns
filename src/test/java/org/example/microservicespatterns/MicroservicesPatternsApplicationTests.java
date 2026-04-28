package org.example.microservicespatterns;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.Map;

import org.example.microservicespatterns.api.PlatformStatusController;
import org.example.microservicespatterns.service.PlatformStatusService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class MicroservicesPatternsApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void statusServiceReturnsExpectedPayload() {
        PlatformStatusService service = new PlatformStatusService();

        Map<String, Object> response = service.getStatus();

        assertThat(response).contains(
                entry("application", "MicroservicesPatterns"),
                entry("status", "UP"),
                entry("documentationLanguage", "ru"),
                entry("logLanguage", "en"));
        assertThat(response).containsKey("timestamp");
    }

    @Test
    void statusControllerDelegatesToService() {
        PlatformStatusService service = new PlatformStatusService();
        PlatformStatusController controller = new PlatformStatusController(service);

        Map<String, Object> response = controller.status();

        assertThat(response).contains(
                entry("application", "MicroservicesPatterns"),
                entry("status", "UP"));
    }

    @Test
    void mainStartsApplication() {
        assertDoesNotThrow(() -> MicroservicesPatternsApplication.main(new String[] {
                "--spring.main.web-application-type=none",
                "--server.port=0"
        }));
    }
}
