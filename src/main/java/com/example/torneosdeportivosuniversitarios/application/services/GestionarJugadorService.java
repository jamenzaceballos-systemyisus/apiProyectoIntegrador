package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.in.GestionarJugadorUseCase;
import com.example.torneosdeportivosuniversitarios.application.port.out.EquipoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.InscripcionRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.JugadorRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.UsuarioRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.exception.CupoExcedidoException;
import com.example.torneosdeportivosuniversitarios.domain.model.Equipo;
import com.example.torneosdeportivosuniversitarios.domain.model.InscripcionJugador;
import com.example.torneosdeportivosuniversitarios.domain.model.Jugador;
import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoEquipo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoJugador;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
public class GestionarJugadorService implements GestionarJugadorUseCase {

    private final JugadorRepositoryPort jugadorRepository;
    private final EquipoRepositoryPort equipoRepository;
    private final InscripcionRepositoryPort inscripcionRepository;
    private final UsuarioRepositoryPort usuarioRepository;

    public GestionarJugadorService(JugadorRepositoryPort jugadorRepository,
                                   EquipoRepositoryPort equipoRepository,
                                   InscripcionRepositoryPort inscripcionRepository,
                                   UsuarioRepositoryPort usuarioRepository) {
        this.jugadorRepository = jugadorRepository;
        this.equipoRepository = equipoRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public Jugador crear(Jugador jugador) {
        Equipo equipo = equipoRepository.findById(jugador.getIdEquipo())
                .orElseThrow(() -> new NoSuchElementException("Equipo con id " + jugador.getIdEquipo() + " no encontrado."));

        if (equipo.getEstado() != EstadoEquipo.ACTIVO) {
            throw new IllegalStateException("No se pueden registrar jugadores en un equipo inactivo.");
        }

        if (jugadorRepository.existsByCedula(jugador.getCedula())) {
            throw new IllegalStateException("Ya existe un jugador registrado con la cédula " + jugador.getCedula());
        }

        // Validar cupo máximo de jugadores activos del equipo
        long totalActivos = jugadorRepository.countByEquipoIdAndEstado(equipo.getIdEquipo(), EstadoJugador.ACTIVO);
        if (totalActivos >= equipo.getCupoMaximoJugadores()) {
            throw new CupoExcedidoException("El equipo '" + equipo.getNombre() +
                    "' ha alcanzado su cupo máximo de " + equipo.getCupoMaximoJugadores() + " jugadores.");
        }

        jugador.setEstado(EstadoJugador.ACTIVO);
        return jugadorRepository.save(jugador);
    }

    @Override
    public Jugador crearParaUsuario(Jugador jugador, String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("Usuario '" + username + "' no encontrado."));

        if (usuario.getIdJugador() != null) {
            throw new IllegalStateException("Tu cuenta ya tiene un jugador vinculado (id " + usuario.getIdJugador() + ").");
        }

        Jugador creado = crear(jugador);
        usuario.setIdJugador(creado.getIdJugador());
        usuarioRepository.save(usuario);
        return creado;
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
                .orElseThrow(() -> new NoSuchElementException("Jugador con id " + id + " no encontrado."));
    }

    @Override
    public Jugador actualizar(Long id, Jugador jugadorActualizado) {
        Jugador jugador = obtenerPorId(id);

        if (!jugador.getCedula().equals(jugadorActualizado.getCedula()) &&
                jugadorRepository.existsByCedula(jugadorActualizado.getCedula())) {
            throw new IllegalStateException("La cédula " + jugadorActualizado.getCedula() + " ya está registrada por otro jugador.");
        }

        // Si cambia de equipo, validar el cupo del nuevo equipo
        if (!jugador.getIdEquipo().equals(jugadorActualizado.getIdEquipo())) {
            Equipo nuevoEquipo = equipoRepository.findById(jugadorActualizado.getIdEquipo())
                    .orElseThrow(() -> new NoSuchElementException("Equipo con id " + jugadorActualizado.getIdEquipo() + " no encontrado."));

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
        obtenerPorId(id);
        jugadorRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InscripcionJugador> listarInscripciones(Long idJugador) {
        if (!jugadorRepository.existsById(idJugador)) {
            throw new NoSuchElementException("Jugador con id " + idJugador + " no encontrado.");
        }
        return inscripcionRepository.findByJugadorId(idJugador);
    }
}
