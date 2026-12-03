package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "partido")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartidoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_partido")
    private Long idPartido;

    @Column(name = "id_torneo", nullable = false)
    private Long idTorneo;

    @Column(name = "id_equipo_local", nullable = false)
    private Long idEquipoLocal;

    @Column(name = "id_equipo_visitante", nullable = false)
    private Long idEquipoVisitante;

    @Column(name = "id_arbitro")
    private Long idArbitro;

    @Column(name = "fecha_partido", nullable = false)
    private LocalDateTime fechaPartido;

    @Column(name = "marcador_local")
    private Integer marcadorLocal;

    @Column(name = "marcador_visitante")
    private Integer marcadorVisitante;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;
}
