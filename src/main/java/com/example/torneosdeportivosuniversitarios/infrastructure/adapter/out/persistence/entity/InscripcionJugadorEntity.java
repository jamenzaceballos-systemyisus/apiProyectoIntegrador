package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "inscripcion_jugador", uniqueConstraints = {
        @UniqueConstraint(name = "uq_jugador_torneo", columnNames = {"id_jugador", "id_torneo"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InscripcionJugadorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_inscripcion")
    private Long idInscripcion;

    @Column(name = "id_jugador", nullable = false)
    private Long idJugador;

    @Column(name = "id_torneo", nullable = false)
    private Long idTorneo;

    @Column(name = "dorsal", nullable = false)
    private Integer dorsal;

    @Column(name = "fecha_inscripcion", nullable = false)
    private LocalDateTime fechaInscripcion;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;
}
