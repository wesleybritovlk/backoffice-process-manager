package com.wesleybritovlk.backofficeprocessmanager.infra;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

class AppConfigTest {

    @Test
    void testRestTemplateBeanCreation() {
        AppConfig config = new AppConfig();
        RestTemplate restTemplate = config.restTemplate();
        assertNotNull(restTemplate);
        assertTrue(restTemplate instanceof RestTemplate);
    }
}
