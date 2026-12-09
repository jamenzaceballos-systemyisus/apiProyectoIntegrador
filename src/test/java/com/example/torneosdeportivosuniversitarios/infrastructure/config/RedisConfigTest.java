package com.example.torneosdeportivosuniversitarios.infrastructure.config;

import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializer;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class RedisConfigTest {

    @Test
    @DisplayName("Configura RedisCacheManager con las cachés del sistema")
    void testRedisCacheManager() {
        RedisConfig redisConfig = new RedisConfig();
        RedisConnectionFactory connectionFactory = mock(RedisConnectionFactory.class);

        CacheManager cacheManager = redisConfig.cacheManager(connectionFactory);

        assertInstanceOf(RedisCacheManager.class, cacheManager);
        ((RedisCacheManager) cacheManager).afterPropertiesSet();
        assertTrue(cacheManager.getCacheNames().containsAll(List.of(
                RedisConfig.CACHE_TABLA_POSICIONES,
                RedisConfig.CACHE_TORNEOS,
                RedisConfig.CACHE_ROLES
        )));
    }

    @Test
    @DisplayName("Serializa y deserializa objetos del dominio en JSON para Redis")
    void testJsonSerialization() {
        RedisSerializer<Object> serializer = RedisSerializer.json();
        Torneo torneo = Torneo.builder()
                .idTorneo(1L)
                .nombre("Copa UNIAJC")
                .disciplina("Fútbol")
                .fechaInicio(LocalDate.of(2026, 5, 1))
                .fechaFin(LocalDate.of(2026, 5, 30))
                .estado(EstadoTorneo.EN_CURSO)
                .build();

        byte[] bytes = serializer.serialize(torneo);
        assertEquals(torneo, serializer.deserialize(bytes));
    }
}
