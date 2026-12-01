package cl.dulcecapricho.productos.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

/** Convierte las excepciones en respuestas JSON uniformes (formato ProblemDetail). */
@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(RecursoNoEncontradoException.class)
	public ProblemDetail noEncontrado(RecursoNoEncontradoException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler(ConflictoException.class)
	public ProblemDetail conflicto(ConflictoException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ProblemDetail integridad(DataIntegrityViolationException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
			"La operación viola una restricción de la base de datos (¿registro duplicado?)");
	}

	@ExceptionHandler(SolicitudInvalidaException.class)
	public ProblemDetail solicitudInvalida(SolicitudInvalidaException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail validacion(MethodArgumentNotValidException ex) {
		Map<String, String> errores = new LinkedHashMap<>();
		ex.getBindingResult().getFieldErrors()
			.forEach(e -> errores.putIfAbsent(e.getField(), e.getDefaultMessage()));
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Hay campos inválidos");
		pd.setProperty("errores", errores);
		return pd;
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ProblemDetail cuerpoIlegible(HttpMessageNotReadableException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
			"El cuerpo de la solicitud no es un JSON válido o tiene valores incorrectos "
				+ "(revisa tipos, fechas en formato ISO y la categoría: Frutales, Especiales o Individuales)");
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ProblemDetail tipoIncorrecto(MethodArgumentTypeMismatchException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
			"Valor inválido para el parámetro '" + ex.getName() + "'");
	}

	@ExceptionHandler(MissingServletRequestPartException.class)
	public ProblemDetail faltaParte(MissingServletRequestPartException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
			"Falta el campo '" + ex.getRequestPartName() + "' en el formulario multipart");
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ProblemDetail archivoGrande(MaxUploadSizeExceededException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(413),
			"La imagen supera el tamaño máximo permitido (5 MB)");
	}
}
