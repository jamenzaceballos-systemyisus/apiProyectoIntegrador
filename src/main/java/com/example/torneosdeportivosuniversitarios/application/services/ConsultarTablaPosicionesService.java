package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.in.ConsultarTablaPosicionesUseCase;
import com.example.torneosdeportivosuniversitarios.application.port.out.EquipoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.PartidoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.TorneoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.exception.RecursoNoEncontradoException;
import com.example.torneosdeportivosuniversitarios.domain.model.Equipo;
import com.example.torneosdeportivosuniversitarios.domain.model.Partido;
import com.example.torneosdeportivosuniversitarios.domain.model.TablaPosicionesItem;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoPartido;
import com.example.torneosdeportivosuniversitarios.domain.service.CalculadoraTablaPosicionesDomainService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ConsultarTablaPosicionesService implements ConsultarTablaPosicionesUseCase {

    private final TorneoRepositoryPort torneoRepository;
    private final PartidoRepositoryPort partidoRepository;
    private final EquipoRepositoryPort equipoRepository;
    private final CalculadoraTablaPosicionesDomainService calculadoraTablaPosiciones;

    public ConsultarTablaPosicionesService(TorneoRepositoryPort torneoRepository,
                                           PartidoRepositoryPort partidoRepository,
                                           EquipoRepositoryPort equipoRepository) {
        this.torneoRepository = torneoRepository;
        this.partidoRepository = partidoRepository;
        this.equipoRepository = equipoRepository;
        this.calculadoraTablaPosiciones = new CalculadoraTablaPosicionesDomainService();
    }

    @Override
    @Cacheable(value = "tablaPosiciones", key = "#idTorneo")
    public List<TablaPosicionesItem> consultar(Long idTorneo) {
        if (!torneoRepository.existsById(idTorneo)) {
            throw new RecursoNoEncontradoException("Torneo con id " + idTorneo + " no encontrado.");
        }

        List<Partido> partidosJugados = partidoRepository.findByTorneoIdAndEstado(idTorneo, EstadoPartido.JUGADO);
        return calculadoraTablaPosiciones.calcular(
                partidosJugados,
                idEquipo -> equipoRepository.findById(idEquipo)
                        .map(Equipo::getNombre)
                        .orElse("Equipo #" + idEquipo)
        );
    }
}
