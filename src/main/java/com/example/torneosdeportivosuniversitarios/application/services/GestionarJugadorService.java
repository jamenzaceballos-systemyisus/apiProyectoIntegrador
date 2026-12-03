package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.in.GestionarJugadorUseCase;
import com.example.torneosdeportivosuniversitarios.application.port.out.EquipoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.InscripcionRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.JugadorRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.exception.CupoExcedidoException;
import com.example.torneosdeportivosuniversitarios.domain.exception.RecursoNoEncontradoException;
import com.example.torneosdeportivosuniversitarios.domain.exception.ReglaNegocioException;
import com.example.torneosdeportivosuniversitarios.domain.model.Equipo;
import com.example.torneosdeportivosuniversitarios.domain.model.InscripcionJugador;
import com.example.torneosdeportivosuniversitarios.domain.model.Jugador;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoEquipo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoJugador;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GestionarJugadorService implements GestionarJugadorUseCase {

    private final JugadorRepositoryPort jugadorRepository;
    private final EquipoRepositoryPort equipoRepository;
    private final InscripcionRepositoryPort inscripcionRepository;

    public GestionarJugadorService(JugadorRepositoryPort jugadorRepository,
                                   EquipoRepositoryPort equipoRepository,
                                   InscripcionRepositoryPort inscripcionRepository) {
        this.jugadorRepository = jugadorRepository;
        this.equipoRepository = equipoRepository;
        this.inscripcionRepository = inscripcionRepository;
    }

    @Override
    public Jugador crear(Jugador jugador) {
        Equipo equipo = equipoRepository.findById(jugador.getIdEquipo())
                .orElseThrow(() -> new RecursoNoEncontradoException("Equipo con id " + jugador.getIdEquipo() + " no encontrado."));

        if (equipo.getEstado() != EstadoEquipo.ACTIVO) {
            throw new ReglaNegocioException("No se pueden registrar jugadores en un equipo inactivo.");
        }

        if (jugadorRepository.existsByCedula(jugador.getCedula())) {
            throw new ReglaNegocioException("Ya existe un jugador registrado con la cédula " + jugador.getCedula());
        }

        // Regla de Negocio 2: Un equipo no puede exceder su cupo_maximo_jugadores
        long totalActivos = jugadorRepository.countByEquipoIdAndEstado(equipo.getIdEquipo(), EstadoJugador.ACTIVO);
        if (totalActivos >= equipo.getCupoMaximoJugadores()) {
            throw new CupoExcedidoException("El equipo '" + equipo.getNombre() +
                    "' ha alcanzado su cupo máximo de " + equipo.getCupoMaximoJugadores() + " jugadores.");
        }

        jugador.setEstado(EstadoJugador.ACTIVO);
        return jugadorRepository.save(jugador);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Jugador> listar() {
        return jugadorRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Jugador obtenerPorId(Long id) {
        return jugadorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Jugador con id " + id + " no encontrado."));
    }

    @Override
    public Jugador actualizar(Long id, Jugador jugadorActualizado) {
        Jugador jugador = obtenerPorId(id);

        if (!jugador.getCedula().equals(jugadorActualizado.getCedula()) &&
                jugadorRepository.existsByCedula(jugadorActualizado.getCedula())) {
            throw new ReglaNegocioException("La cédula " + jugadorActualizado.getCedula() + " ya está registrada por otro jugador.");
        }

        // Si cambia de equipo, validar el cupo del nuevo equipo
        if (!jugador.getIdEquipo().equals(jugadorActualizado.getIdEquipo())) {
            Equipo nuevoEquipo = equipoRepository.findById(jugadorActualizado.getIdEquipo())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Equipo con id " + jugadorActualizado.getIdEquipo() + " no encontrado."));

            long totalActivos = jugadorRepository.countByEquipoIdAndEstado(nuevoEquipo.getIdEquipo(), EstadoJugador.ACTIVO);
            if (totalActivos >= nuevoEquipo.getCupoMaximoJugadores()) {
                throw new CupoExcedidoException("El nuevo equipo '" + nuevoEquipo.getNombre() +
                        "' ha alcanzado su cupo máximo de " + nuevoEquipo.getCupoMaximoJugadores() + " jugadores.");
            }
            jugador.setIdEquipo(jugadorActualizado.getIdEquipo());
        }

        jugador.setCedula(jugadorActualizado.getCedula());
        jugador.setNombres(jugadorActualizado.getNombres());
        jugador.setApellidos(jugadorActualizado.getApellidos());
        jugador.setPosicion(jugadorActualizado.getPosicion());
        if (jugadorActualizado.getEstado() != null) {
            jugador.setEstado(jugadorActualizado.getEstado());
        }

        return jugadorRepository.save(jugador);
    }

    @Override
    public void eliminar(Long id) {
        Jugador jugador = obtenerPorId(id);
        // Desactivar o eliminar
        jugadorRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InscripcionJugador> listarInscripciones(Long idJugador) {
        if (!jugadorRepository.existsById(idJugador)) {
            throw new RecursoNoEncontradoException("Jugador con id " + idJugador + " no encontrado.");
        }
        return inscripcionRepository.findByJugadorId(idJugador);
    }
}
