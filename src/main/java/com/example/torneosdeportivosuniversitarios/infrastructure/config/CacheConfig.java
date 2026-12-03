package com.example.torneosdeportivosuniversitarios.infrastructure.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@EnableCaching
public class CacheConfig {

    public static final String CACHE_TABLA_POSICIONES = "tablaPosiciones";
    public static final String CACHE_TORNEOS = "torneos";
    public static final String CACHE_ROLES = "roles";

    @Bean
    public CacheManager cacheManager() {
        ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager();
        cacheManager.setCacheNames(List.of(CACHE_TABLA_POSICIONES, CACHE_TORNEOS, CACHE_ROLES));
        return cacheManager;
    }
}
