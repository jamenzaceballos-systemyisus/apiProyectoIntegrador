package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EquipoRequestDTO {

    @NotBlank(message = "El nombre del equipo es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
    private String nombre;

    @Size(max = 150, message = "La facultad/programa no puede superar los 150 caracteres")
    private String facultadPrograma;

    @NotNull(message = "El cupo máximo de jugadores es obligatorio")
    @Min(value = 1, message = "El cupo máximo de jugadores debe ser al menos 1")
    private Integer cupoMaximoJugadores;

    private String estado;
}
