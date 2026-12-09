package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.in.GestionarEquipoUseCase;
import com.example.torneosdeportivosuniversitarios.application.port.out.EquipoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.JugadorRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.PartidoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.Equipo;
import com.example.torneosdeportivosuniversitarios.domain.model.Jugador;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoEquipo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoJugador;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
public class GestionarEquipoService implements GestionarEquipoUseCase {

    private final EquipoRepositoryPort equipoRepository;
    private final JugadorRepositoryPort jugadorRepository;
    private final PartidoRepositoryPort partidoRepository;

    public GestionarEquipoService(EquipoRepositoryPort equipoRepository,
                                  JugadorRepositoryPort jugadorRepository,
                                  PartidoRepositoryPort partidoRepository) {
        this.equipoRepository = equipoRepository;
        this.jugadorRepository = jugadorRepository;
        this.partidoRepository = partidoRepository;
    }

    @Override
    public Equipo crear(Equipo equipo) {
        if (equipo.getCupoMaximoJugadores() == null || equipo.getCupoMaximoJugadores() <= 0) {
            throw new IllegalStateException("El cupo máximo de jugadores debe ser mayor a cero.");
        }
        equipo.setEstado(EstadoEquipo.ACTIVO);
        equipo.setFechaCreacion(LocalDateTime.now());
        Equipo guardado = equipoRepository.save(equipo);
        guardado.setCantidadIntegrantes(0);
        return guardado;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipo> listar() {
        List<Equipo> equipos = equipoRepository.findAll();
        equipos.forEach(this::cargarCantidadIntegrantes);
        return equipos;
    }

    @Override
    @Transactional(readOnly = true)
    public Equipo obtenerPorId(Long id) {
        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Equipo con id " + id + " no encontrado."));
        cargarCantidadIntegrantes(equipo);
        return equipo;
    }

    @Override
    public Equipo actualizar(Long id, Equipo equipoActualizado) {
        Equipo equipo = obtenerPorId(id);
        if (equipoActualizado.getCupoMaximoJugadores() != null && equipoActualizado.getCupoMaximoJugadores() <= 0) {
            throw new IllegalStateException("El cupo máximo de jugadores debe ser mayor a cero.");
        }

        equipo.setNombre(equipoActualizado.getNombre());
        equipo.setFacultadPrograma(equipoActualizado.getFacultadPrograma());
        if (equipoActualizado.getCupoMaximoJugadores() != null) {
            equipo.setCupoMaximoJugadores(equipoActualizado.getCupoMaximoJugadores());
        }
        if (equipoActualizado.getEstado() != null) {
            equipo.setEstado(equipoActualizado.getEstado());
        }

        Equipo guardado = equipoRepository.save(equipo);
        cargarCantidadIntegrantes(guardado);
        return guardado;
    }

    private void cargarCantidadIntegrantes(Equipo equipo) {
        if (equipo != null && equipo.getIdEquipo() != null) {
            long totalActivos = jugadorRepository.countByEquipoIdAndEstado(equipo.getIdEquipo(), EstadoJugador.ACTIVO);
            equipo.setCantidadIntegrantes((int) totalActivos);
        }
    }

    @Override
    public void eliminarOInactivar(Long id) {
        Equipo equipo = obtenerPorId(id);
        boolean tienePartidosJugados = partidoRepository.existsPlayedMatchesByEquipoId(id);

        if (tienePartidosJugados) {
            // Si ya jugó partidos, solo se permite inactivar el equipo
            equipo.setEstado(EstadoEquipo.INACTIVO);
            equipoRepository.save(equipo);
            return;
        }

        if (!jugadorRepository.findByEquipoId(id).isEmpty()) {
            throw new IllegalStateException("No se puede eliminar el equipo porque tiene jugadores registrados. " +
                    "Reasigna o elimina sus jugadores, o inactiva el equipo.");
        }

        if (partidoRepository.existsMatchesByEquipoId(id)) {
            throw new IllegalStateException("No se puede eliminar el equipo porque tiene partidos programados. " +
                    "Cancela esos partidos o inactiva el equipo.");
        }

        equipoRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Jugador> listarJugadoresPorEquipo(Long idEquipo) {
        if (!equipoRepository.existsById(idEquipo)) {
            throw new NoSuchElementException("Equipo con id " + idEquipo + " no encontrado.");
        }
        return jugadorRepository.findByEquipoId(idEquipo);
    }
}
