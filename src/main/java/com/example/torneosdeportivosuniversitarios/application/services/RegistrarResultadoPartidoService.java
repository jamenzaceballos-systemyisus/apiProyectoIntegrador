package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.in.RegistrarResultadoPartidoUseCase;
import com.example.torneosdeportivosuniversitarios.application.port.out.EquipoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.PartidoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.TorneoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.UsuarioRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.exception.RecursoNoEncontradoException;
import com.example.torneosdeportivosuniversitarios.domain.exception.ReglaNegocioException;
import com.example.torneosdeportivosuniversitarios.domain.exception.TorneoNoDisponibleException;
import com.example.torneosdeportivosuniversitarios.domain.model.Partido;
import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoPartido;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;
import com.example.torneosdeportivosuniversitarios.application.port.out.TorneoEventPublisherPort;
import com.example.torneosdeportivosuniversitarios.domain.model.events.ResultadoPartidoEvent;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class RegistrarResultadoPartidoService implements RegistrarResultadoPartidoUseCase {

    private final PartidoRepositoryPort partidoRepository;
    private final TorneoRepositoryPort torneoRepository;
    private final EquipoRepositoryPort equipoRepository;
    private final UsuarioRepositoryPort usuarioRepository;
    private final TorneoEventPublisherPort eventPublisher;

    public RegistrarResultadoPartidoService(PartidoRepositoryPort partidoRepository,
                                            TorneoRepositoryPort torneoRepository,
                                            EquipoRepositoryPort equipoRepository,
                                            UsuarioRepositoryPort usuarioRepository,
                                            TorneoEventPublisherPort eventPublisher) {
        this.partidoRepository = partidoRepository;
        this.torneoRepository = torneoRepository;
        this.equipoRepository = equipoRepository;
        this.usuarioRepository = usuarioRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Partido programar(Partido partido) {
        if (partido.getIdEquipoLocal().equals(partido.getIdEquipoVisitante())) {
            throw new ReglaNegocioException("El equipo local y el equipo visitante deben ser diferentes.");
        }

        if (!torneoRepository.existsById(partido.getIdTorneo())) {
            throw new RecursoNoEncontradoException("Torneo con id " + partido.getIdTorneo() + " no encontrado.");
        }

        if (!equipoRepository.existsById(partido.getIdEquipoLocal())) {
            throw new RecursoNoEncontradoException("Equipo local con id " + partido.getIdEquipoLocal() + " no encontrado.");
        }

        if (!equipoRepository.existsById(partido.getIdEquipoVisitante())) {
            throw new RecursoNoEncontradoException("Equipo visitante con id " + partido.getIdEquipoVisitante() + " no encontrado.");
        }

        if (partido.getIdArbitro() != null) {
            Usuario arbitro = usuarioRepository.findById(partido.getIdArbitro())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Usuario árbitro con id " + partido.getIdArbitro() + " no encontrado."));
            if (arbitro.getRol() == null || !"ROLE_ARBITRO".equalsIgnoreCase(arbitro.getRol().getNombre())) {
                throw new ReglaNegocioException("El usuario asignado debe tener el rol ROLE_ARBITRO.");
            }
        }

        partido.setEstado(EstadoPartido.PROGRAMADO);
        return partidoRepository.save(partido);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Partido> listar(Long idTorneo, Long idEquipo, EstadoPartido estado) {
        return partidoRepository.findAll(idTorneo, idEquipo, estado);
    }

    @Override
    @CacheEvict(value = "tablaPosiciones", allEntries = true)
    public Partido registrarResultado(Long idPartido, Integer marcadorLocal, Integer marcadorVisitante) {
        Partido partido = partidoRepository.findById(idPartido)
                .orElseThrow(() -> new RecursoNoEncontradoException("Partido con id " + idPartido + " no encontrado."));

        Torneo torneo = torneoRepository.findById(partido.getIdTorneo())
                .orElseThrow(() -> new RecursoNoEncontradoException("Torneo con id " + partido.getIdTorneo() + " no encontrado."));

        // Regla de Negocio 3: No se puede registrar resultado de un Partido si el Torneo no está en estado EN_CURSO
        if (torneo.getEstado() != EstadoTorneo.EN_CURSO) {
            throw new TorneoNoDisponibleException("No se puede registrar el resultado porque el torneo está en estado '" +
                    torneo.getEstado() + "'. Debe estar EN_CURSO.");
        }

        if (marcadorLocal == null || marcadorLocal < 0 || marcadorVisitante == null || marcadorVisitante < 0) {
            throw new ReglaNegocioException("Los marcadores deben ser números enteros iguales o mayores a cero.");
        }

        partido.setMarcadorLocal(marcadorLocal);
        partido.setMarcadorVisitante(marcadorVisitante);
        partido.setEstado(EstadoPartido.JUGADO);

        Partido guardado = partidoRepository.save(partido);

        // Publicar evento asíncrono en cola AMQP RabbitMQ
        if (eventPublisher != null) {
            eventPublisher.publicarResultadoRegistrado(ResultadoPartidoEvent.builder()
                    .idPartido(guardado.getIdPartido())
                    .idTorneo(guardado.getIdTorneo())
                    .idEquipoLocal(guardado.getIdEquipoLocal())
                    .idEquipoVisitante(guardado.getIdEquipoVisitante())
                    .marcadorLocal(guardado.getMarcadorLocal())
                    .marcadorVisitante(guardado.getMarcadorVisitante())
                    .fechaRegistro(LocalDateTime.now())
                    .build());
        }

        return guardado;
    }

    @Override
    public Partido aplazar(Long idPartido) {
        Partido partido = partidoRepository.findById(idPartido)
                .orElseThrow(() -> new RecursoNoEncontradoException("Partido con id " + idPartido + " no encontrado."));

        if (partido.getEstado() == EstadoPartido.JUGADO) {
            throw new ReglaNegocioException("No se puede aplazar un partido que ya fue jugado.");
        }

        partido.setEstado(EstadoPartido.APLAZADO);
        return partidoRepository.save(partido);
    }
}
