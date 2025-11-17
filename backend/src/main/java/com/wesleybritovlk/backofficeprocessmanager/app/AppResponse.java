package com.wesleybritovlk.backofficeprocessmanager.app;

public record AppResponse(
        String name,
        String version,
        String description,
        String docSwagger,
        String docRedoc,
        String api,
        String database) {
}
