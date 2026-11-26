package com.uniajc.torneos.domain.model;

import com.uniajc.torneos.domain.model.enums.EstadoUsuario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {
    private Long idUsuario;
    private String username;
    private String email;
    private String password;
    private EstadoUsuario estado;
    private Rol rol;
    private Long idJugador;
    private LocalDateTime fechaCreacion;
}
