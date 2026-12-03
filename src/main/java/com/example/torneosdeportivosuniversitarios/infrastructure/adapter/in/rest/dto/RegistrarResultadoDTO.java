package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrarResultadoDTO {

    @NotNull(message = "El marcador local es obligatorio")
    @Min(value = 0, message = "El marcador local no puede ser negativo")
    private Integer marcadorLocal;

    @NotNull(message = "El marcador visitante es obligatorio")
    @Min(value = 0, message = "El marcador visitante no puede ser negativo")
    private Integer marcadorVisitante;
}
