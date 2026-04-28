package org.example.microservicespatterns.service;

import java.time.Instant;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PlatformStatusService {

    private static final Logger log = LoggerFactory.getLogger(PlatformStatusService.class);

    public Map<String, Object> getStatus() {
        log.info("Building platform status response for microservice patterns workspace");

        return Map.of(
                "application", "MicroservicesPatterns",
                "status", "UP",
                "timestamp", Instant.now().toString(),
                "documentationLanguage", "ru",
                "logLanguage", "en");
    }
}
