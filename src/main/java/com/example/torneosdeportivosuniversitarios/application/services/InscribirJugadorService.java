package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.in.InscribirJugadorUseCase;
import com.example.torneosdeportivosuniversitarios.application.port.out.EquipoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.InscripcionRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.JugadorRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.TorneoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.exception.CupoExcedidoException;
import com.example.torneosdeportivosuniversitarios.domain.exception.InscripcionDuplicadaException;
import com.example.torneosdeportivosuniversitarios.domain.exception.RecursoNoEncontradoException;
import com.example.torneosdeportivosuniversitarios.domain.exception.ReglaNegocioException;
import com.example.torneosdeportivosuniversitarios.domain.exception.TorneoNoDisponibleException;
import com.example.torneosdeportivosuniversitarios.domain.model.Equipo;
import com.example.torneosdeportivosuniversitarios.domain.model.InscripcionJugador;
import com.example.torneosdeportivosuniversitarios.domain.model.Jugador;
import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoInscripcion;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoJugador;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;
import com.example.torneosdeportivosuniversitarios.application.port.out.TorneoEventPublisherPort;
import com.example.torneosdeportivosuniversitarios.domain.model.events.InscripcionJugadorEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class InscribirJugadorService implements InscribirJugadorUseCase {

    private final InscripcionRepositoryPort inscripcionRepository;
    private final JugadorRepositoryPort jugadorRepository;
    private final TorneoRepositoryPort torneoRepository;
    private final EquipoRepositoryPort equipoRepository;
    private final TorneoEventPublisherPort eventPublisher;

    public InscribirJugadorService(InscripcionRepositoryPort inscripcionRepository,
                                  JugadorRepositoryPort jugadorRepository,
                                  TorneoRepositoryPort torneoRepository,
                                  EquipoRepositoryPort equipoRepository,
                                  TorneoEventPublisherPort eventPublisher) {
        this.inscripcionRepository = inscripcionRepository;
        this.jugadorRepository = jugadorRepository;
        this.torneoRepository = torneoRepository;
        this.equipoRepository = equipoRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public InscripcionJugador inscribir(Long idJugador, Long idTorneo, Integer dorsal) {
        Jugador jugador = jugadorRepository.findById(idJugador)
                .orElseThrow(() -> new RecursoNoEncontradoException("Jugador con id " + idJugador + " no encontrado."));

        if (jugador.getEstado() != EstadoJugador.ACTIVO) {
            throw new ReglaNegocioException("El jugador no se encuentra activo.");
        }

        Equipo equipo = equipoRepository.findById(jugador.getIdEquipo())
                .orElseThrow(() -> new RecursoNoEncontradoException("Equipo con id " + jugador.getIdEquipo() + " no encontrado."));

        Torneo torneo = torneoRepository.findById(idTorneo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Torneo con id " + idTorneo + " no encontrado."));

        if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
            throw new TorneoNoDisponibleException("No es posible inscribir jugadores en un torneo finalizado.");
        }

        // Regla de Negocio 1: Un jugador no puede inscribirse dos veces en el mismo torneo
        if (inscripcionRepository.existsByJugadorIdAndTorneoId(idJugador, idTorneo)) {
            throw new InscripcionDuplicadaException("El jugador ya se encuentra inscrito en este torneo.");
        }

        // Regla de Negocio 2 y Especificación 5.6: Validar cupo del equipo en la inscripción
        long inscritosEquipo = inscripcionRepository.countInscritosByEquipoAndTorneo(jugador.getIdEquipo(), idTorneo);
        if (inscritosEquipo >= equipo.getCupoMaximoJugadores()) {
            throw new CupoExcedidoException("El equipo '" + equipo.getNombre() +
                    "' ha alcanzado su cupo máximo de " + equipo.getCupoMaximoJugadores() + " jugadores inscritos en este torneo.");
        }

        // Regla de Negocio 6: El dorsal debe ser único dentro del mismo equipo y torneo
        if (dorsal == null || dorsal <= 0) {
            throw new ReglaNegocioException("El número de dorsal debe ser un entero positivo.");
        }

        boolean dorsalOcupado = inscripcionRepository.existsDorsalInEquipoAndTorneo(jugador.getIdEquipo(), idTorneo, dorsal);
        if (dorsalOcupado) {
            throw new ReglaNegocioException("El dorsal " + dorsal + " ya está asignado a otro jugador del mismo equipo en este torneo.");
        }

        InscripcionJugador inscripcion = InscripcionJugador.builder()
                .idJugador(idJugador)
                .idTorneo(idTorneo)
                .dorsal(dorsal)
                .fechaInscripcion(LocalDateTime.now())
                .estado(EstadoInscripcion.INSCRITO)
                .build();

        InscripcionJugador guardada = inscripcionRepository.save(inscripcion);

        // Publicar evento en cola AMQP RabbitMQ
        if (eventPublisher != null) {
            eventPublisher.publicarInscripcionRealizada(InscripcionJugadorEvent.builder()
                    .idInscripcion(guardada.getIdInscripcion())
                    .idJugador(guardada.getIdJugador())
                    .idTorneo(guardada.getIdTorneo())
                    .dorsal(guardada.getDorsal())
                    .fechaInscripcion(guardada.getFechaInscripcion())
                    .build());
        }

        return guardada;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InscripcionJugador> listar() {
        return inscripcionRepository.findAll();
    }

    @Override
    public InscripcionJugador retirar(Long idInscripcion) {
        InscripcionJugador inscripcion = inscripcionRepository.findById(idInscripcion)
                .orElseThrow(() -> new RecursoNoEncontradoException("Inscripción con id " + idInscripcion + " no encontrada."));

        inscripcion.setEstado(EstadoInscripcion.RETIRADO);
        return inscripcionRepository.save(inscripcion);
    }
}
