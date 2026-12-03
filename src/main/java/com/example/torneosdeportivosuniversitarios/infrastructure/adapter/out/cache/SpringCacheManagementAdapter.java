package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.cache;

import com.example.torneosdeportivosuniversitarios.application.port.out.CacheManagementPort;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SpringCacheManagementAdapter implements CacheManagementPort {

    private final CacheManager cacheManager;

    public SpringCacheManagementAdapter(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    @Override
    public void limpiarCaches(List<String> nombresCache) {
        for (String nombre : nombresCache) {
            Cache cache = cacheManager.getCache(nombre);
            if (cache != null) {
                cache.clear();
            }
        }
    }

    @Override
    public List<String> obtenerNombresCache() {
        return new ArrayList<>(cacheManager.getCacheNames());
    }
}
