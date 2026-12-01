package com.dulcecapricho.usuario.dto;

import java.time.LocalDateTime;
import java.time.ZoneId;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CodigoRecuperacionResponseDTO {

	@NotNull
	private Long idCodigo;

	@NotNull
	private Long idUsuario;

	@NotNull
	private LocalDateTime vencimiento;

	public boolean isActivo() {
		return vencimiento != null && vencimiento.isAfter(LocalDateTime.now(ZoneId.of("UTC")));
	}

}
