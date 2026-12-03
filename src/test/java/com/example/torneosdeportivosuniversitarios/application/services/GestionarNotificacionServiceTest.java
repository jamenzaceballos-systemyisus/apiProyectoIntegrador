package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.out.NotificacionRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.Notificacion;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.TipoNotificacion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestionarNotificacionServiceTest {

    @Mock
    private NotificacionRepositoryPort notificacionRepository;

    @InjectMocks
    private GestionarNotificacionService notificacionService;

    @Test
    @DisplayName("Notificaciones: Registra una notificación con valores por defecto y estado no leída")
    void testRegistrarNotificacion() {
        Notificacion entrada = Notificacion.builder()
                .titulo("Inicio de torneo")
                .mensaje("La Copa UNIAJC ha iniciado.")
                .build();

        when(notificacionRepository.save(any(Notificacion.class))).thenAnswer(inv -> {
            Notificacion n = inv.getArgument(0);
            n.setIdNotificacion(1L);
            return n;
        });

        Notificacion creada = notificacionService.registrar(entrada);

        assertEquals(1L, creada.getIdNotificacion());
        assertEquals(TipoNotificacion.SISTEMA, creada.getTipo());
        assertEquals("GENERAL", creada.getDestinatario());
        assertFalse(creada.isLeida());
        assertNotNull(creada.getFechaCreacion());
    }

    @Test
    @DisplayName("Notificaciones: Marca todas las notificaciones pendientes de un destinatario como leídas")
    void testMarcarTodasComoLeidas() {
        Notificacion n1 = Notificacion.builder().idNotificacion(1L).destinatario("admin").leida(false).build();
        Notificacion n2 = Notificacion.builder().idNotificacion(2L).destinatario("admin").leida(true).build();
        Notificacion n3 = Notificacion.builder().idNotificacion(3L).destinatario("admin").leida(false).build();

        when(notificacionRepository.findByDestinatario("admin")).thenReturn(List.of(n1, n2, n3));
        when(notificacionRepository.save(any(Notificacion.class))).thenAnswer(inv -> inv.getArgument(0));

        int actualizadas = notificacionService.marcarTodasComoLeidas("admin");

        assertEquals(2, actualizadas);
        assertTrue(n1.isLeida());
        assertTrue(n3.isLeida());
        verify(notificacionRepository, times(2)).save(any(Notificacion.class));
    }

    @Test
    @DisplayName("Notificaciones: Marca una notificación individual como leída")
    void testMarcarComoLeida() {
        Notificacion n = Notificacion.builder().idNotificacion(5L).leida(false).build();
        when(notificacionRepository.findById(5L)).thenReturn(Optional.of(n));
        when(notificacionRepository.save(any(Notificacion.class))).thenAnswer(inv -> inv.getArgument(0));

        Notificacion leida = notificacionService.marcarComoLeida(5L);

        assertTrue(leida.isLeida());
    }
}
