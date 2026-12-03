package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto;

import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoUsuario;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioEstadoRequestDTO {

    @NotNull(message = "El estado es obligatorio (ACTIVO o BLOQUEADO)")
    private EstadoUsuario estado;
}
