package com.quejapp.quejapi.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lo único que el cliente puede decidir al radicar una PQRS.
 * Todo lo demás (usuario, estado, referencia, fechas, respuesta...) lo fija el servidor.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateComplaintRequest {

    /** 0 Petición, 1 Queja, 2 Reclamo, 3 Sugerencia, 4 Felicitación */
    @NotNull(message = "El tipo es obligatorio")
    @Min(value = 0, message = "Tipo inválido")
    @Max(value = 4, message = "Tipo inválido")
    private Integer type;

    /** 0 a 8. Si no se envía se usa 0. */
    @Min(value = 0, message = "Categoría inválida")
    @Max(value = 8, message = "Categoría inválida")
    private Integer category;

    @NotBlank(message = "El asunto es obligatorio")
    @Size(max = 200, message = "El asunto no puede superar 200 caracteres")
    private String subject;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 2000, message = "La descripción no puede superar 2000 caracteres")
    private String description;
}
