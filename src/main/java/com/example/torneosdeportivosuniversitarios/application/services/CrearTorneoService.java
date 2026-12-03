package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.in.CrearTorneoUseCase;
import com.example.torneosdeportivosuniversitarios.application.port.out.TorneoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.exception.RecursoNoEncontradoException;
import com.example.torneosdeportivosuniversitarios.domain.exception.ReglaNegocioException;
import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.DisciplinaTorneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class CrearTorneoService implements CrearTorneoUseCase {

    private final TorneoRepositoryPort torneoRepository;

    public CrearTorneoService(TorneoRepositoryPort torneoRepository) {
        this.torneoRepository = torneoRepository;
    }

    @Override
    @CacheEvict(value = {"torneos", "tablaPosiciones"}, allEntries = true)
    public Torneo crear(Torneo torneo) {
        validarTorneo(torneo);
        torneo.setEstado(EstadoTorneo.PLANIFICADO);
        torneo.setFechaCreacion(LocalDateTime.now());
        return torneoRepository.save(torneo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Torneo> listar(String disciplina, EstadoTorneo estado) {
        return torneoRepository.findAll(disciplina, estado);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "torneos", key = "#id")
    public Torneo obtenerPorId(Long id) {
        return torneoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Torneo con id " + id + " no encontrado."));
    }

    @Override
    @CacheEvict(value = {"torneos", "tablaPosiciones"}, allEntries = true)
    public Torneo actualizar(Long id, Torneo torneoActualizado) {
        Torneo torneo = obtenerPorId(id);
        if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
            throw new ReglaNegocioException("No se puede editar un torneo que ya se encuentra finalizado.");
        }

        validarTorneo(torneoActualizado);

        torneo.setNombre(torneoActualizado.getNombre());
        torneo.setDisciplina(torneoActualizado.getDisciplina());
        torneo.setFechaInicio(torneoActualizado.getFechaInicio());
        torneo.setFechaFin(torneoActualizado.getFechaFin());

        return torneoRepository.save(torneo);
    }

    @Override
    @CacheEvict(value = {"torneos", "tablaPosiciones"}, allEntries = true)
    public Torneo iniciar(Long id) {
        Torneo torneo = obtenerPorId(id);
        if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
            throw new ReglaNegocioException("No se puede iniciar un torneo que ya ha sido finalizado.");
        }
        torneo.setEstado(EstadoTorneo.EN_CURSO);
        return torneoRepository.save(torneo);
    }

    @Override
    @CacheEvict(value = {"torneos", "tablaPosiciones"}, allEntries = true)
    public Torneo cerrar(Long id) {
        Torneo torneo = obtenerPorId(id);
        torneo.setEstado(EstadoTorneo.FINALIZADO);
        return torneoRepository.save(torneo);
    }

    private void validarTorneo(Torneo torneo) {
        if (!DisciplinaTorneo.esValida(torneo.getDisciplina())) {
            throw new ReglaNegocioException("Disciplina inválida: '" + torneo.getDisciplina() +
                    "'. Disciplinas permitidas: " + DisciplinaTorneo.getDisciplinasPermitidas());
        }

        if (torneo.getFechaFin() == null || torneo.getFechaInicio() == null ||
                !torneo.getFechaFin().isAfter(torneo.getFechaInicio())) {
            throw new ReglaNegocioException("La fecha de fin debe ser posterior a la fecha de inicio.");
        }
    }
}
