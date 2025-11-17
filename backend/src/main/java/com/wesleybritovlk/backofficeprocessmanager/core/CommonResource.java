package com.wesleybritovlk.backofficeprocessmanager.core;

import java.util.AbstractMap.SimpleEntry;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.data.domain.Page;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import lombok.val;

public interface CommonResource {

    public static String toJsonStr(Object jsonObj) {
        try {
            val mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            return mapper.writeValueAsString(jsonObj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting to JSON", e);
        }
    }

    public static Map<String, Object> toMessage(String message) {
        return hashMap(entry("message", message));
    }

    public static Map<String, Object> toMessage(String message, Object data) {
        return hashMap(entry("message", message), entry("data", data));
    }

    public static Map<String, Object> toData(Object data) {
        return hashMap(entry("data", data));
    }

    public static <T> Map<String, Object> toPage(Page<T> page) {
        return hashMap(entry("data", page.getContent()),
                entry("current_page", page.getNumber()),
                entry("page_size", page.getSize()),
                entry("total_pages", page.getTotalPages()),
                entry("total_elements", page.getTotalElements()),
                entry("is_first", page.isFirst()),
                entry("is_last", page.isLast()),
                entry("empty", page.isEmpty()));
    }

    public static <K, V> SimpleEntry<K, V> entry(K key, V value) {
        return new SimpleEntry<>(key, value);
    }

    @SafeVarargs
    public static <K, V> Map<K, V> hashMap(SimpleEntry<K, V>... entries) {
        Map<K, V> map = new HashMap<>();
        for (SimpleEntry<K, V> entry : entries) {
            map.putIfAbsent(entry.getKey(), entry.getValue());
        }
        return map;
    }

    public static <K, V> SimpleEntry<K, Function<K, V>> entryFn(K key, Function<K, V> valueFn) {
        return new SimpleEntry<>(key, valueFn);
    }

    @SafeVarargs
    public static <K, V> Map<K, Function<K, V>> hashMapFn(SimpleEntry<K, Function<K, V>>... entries) {
        Map<K, Function<K, V>> map = new HashMap<>();
        for (SimpleEntry<K, Function<K, V>> entry : entries) {
            map.putIfAbsent(entry.getKey(), entry.getValue());
        }
        return map;
    }
}
