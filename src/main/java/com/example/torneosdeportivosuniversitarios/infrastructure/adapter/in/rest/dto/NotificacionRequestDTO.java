package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto;

import com.example.torneosdeportivosuniversitarios.domain.model.enums.TipoNotificacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionRequestDTO {

    private TipoNotificacion tipo;

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 150, message = "El título no puede superar los 150 caracteres")
    private String titulo;

    @NotBlank(message = "El mensaje es obligatorio")
    @Size(max = 500, message = "El mensaje no puede superar los 500 caracteres")
    private String mensaje;

    @Size(max = 120, message = "El destinatario no puede superar los 120 caracteres")
    private String destinatario;

    private Long referenciaId;
}
