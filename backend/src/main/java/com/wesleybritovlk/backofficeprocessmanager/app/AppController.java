package com.wesleybritovlk.backofficeprocessmanager.app;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wesleybritovlk.backofficeprocessmanager.core.CommonResource;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.val;

@RestController
@RequiredArgsConstructor
public class AppController {
        private final AppService service;

    @GetMapping
    public ResponseEntity<Map<String, Object>> get(HttpServletRequest request) {
        val response = service.get(request);
        val resource = CommonResource.toData(response);
        return ResponseEntity.ok(resource);
    }
}
