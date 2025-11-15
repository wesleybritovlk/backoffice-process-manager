package com.wesleybritovlk.backofficeprocessmanager.app;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.extern.slf4j.Slf4j;

public interface AppService {
    AppResponse get(HttpServletRequest request);
}

@Slf4j
@Service
@RequiredArgsConstructor
class AppServiceImpl implements AppService {
    private final DataSource dataSource;

    @Value("${spring.application.name}")
    private String appName;
    @Value("${spring.application.version}")
    private String appVersion;
    @Value("${spring.application.description}")
    private String appDescription;

    private String pingDb() {
        try {
            CompletableFuture.runAsync(() -> {
                try (var conn = dataSource.getConnection()) {
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }).get(1, TimeUnit.SECONDS);
            return "UP";
        } catch (Exception e) {
            log.error("Database connection failed: {}", e.getMessage());
            return "DOWN";
        }
    }

    @Override
    public AppResponse get(HttpServletRequest request) {
        log.info("Fetching application info");
        val requestUrl = request.getRequestURL().toString();
        val dbStatus = pingDb();
        return new AppResponse(
                appName,
                appVersion,
                appDescription,
                requestUrl + "docs",
                requestUrl + "redoc",
                "UP",
                dbStatus);
    }

}