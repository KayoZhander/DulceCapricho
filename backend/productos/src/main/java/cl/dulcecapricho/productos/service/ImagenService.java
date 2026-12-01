package cl.dulcecapricho.productos.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import cl.dulcecapricho.productos.exception.SolicitudInvalidaException;
import lombok.extern.slf4j.Slf4j;

/**
 * Guarda, borra y arma el link de las imágenes subidas.
 * En la base se guarda solo la ruta relativa ("/imagenes/uuid.jpg"); el link completo
 * se arma al responder usando app.base-url.
 */
@Service
@Slf4j
public class ImagenService {
	/** Prefijo de las rutas propias; coincide con el handler que sirve los archivos (WebConfig). */
	public static final String PREFIJO = "/imagenes/";

	private final Path directorio;
	private final String baseUrl;

	public ImagenService(
		@Value("${app.imagenes.directorio:uploads/imagenes}") String directorio,
		@Value("${app.base-url:http://localhost:8080}") String baseUrl
	) throws IOException {
		this.directorio = Path.of(directorio).toAbsolutePath().normalize();
		this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
		Files.createDirectories(this.directorio);
	}

	public Path getDirectorio() {
		return directorio;
	}

	/** Valida y guarda la imagen. Retorna la ruta relativa que se debe guardar en el producto. */
	public String guardar(MultipartFile archivo) {
		if (archivo == null || archivo.isEmpty())
			throw new SolicitudInvalidaException("Debes enviar un archivo de imagen en el campo 'archivo'");

		byte[] datos;
		try {
			datos = archivo.getBytes();
		} catch (IOException e) {
			throw new UncheckedIOException("No se pudo leer el archivo subido", e);
		}

		// Se mira el contenido real (no el Content-Type ni el nombre, que el cliente puede falsear)
		String extension = extensionSegunContenido(datos);
		if (extension == null)
			throw new SolicitudInvalidaException("Formato no soportado. Usa una imagen JPG, PNG, WEBP o GIF");

		String nombre = UUID.randomUUID() + "." + extension;
		try {
			Files.write(directorio.resolve(nombre), datos);
		} catch (IOException e) {
			throw new UncheckedIOException("No se pudo guardar la imagen", e);
		}

		String ruta = PREFIJO + nombre;
		// si la transacción de base de datos falla, no dejamos el archivo huérfano
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
				@Override
				public void afterCompletion(int status) {
					if (status != STATUS_COMMITTED)
						borrarArchivo(ruta);
				}
			});
		}
		return ruta;
	}

	/** Borra el archivo cuando la transacción termina bien (así no se pierde si la BD falla). */
	public void eliminarTrasCommit(String ruta) {
		if (!esPropia(ruta))
			return;
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
				@Override
				public void afterCommit() {
					borrarArchivo(ruta);
				}
			});
		} else {
			borrarArchivo(ruta);
		}
	}

	/** Solo borra archivos que están dentro de la carpeta de imágenes; ignora links externos. */
	public void borrarArchivo(String ruta) {
		if (!esPropia(ruta))
			return;
		Path archivo = directorio.resolve(ruta.substring(PREFIJO.length())).normalize();
		if (!archivo.startsWith(directorio)) {
			log.warn("Se ignoró un intento de borrar fuera de la carpeta de imágenes: {}", ruta);
			return;
		}
		try {
			Files.deleteIfExists(archivo);
		} catch (IOException e) {
			log.warn("No se pudo borrar la imagen {}", archivo, e);
		}
	}

	public boolean esPropia(String ruta) {
		return ruta != null && ruta.startsWith(PREFIJO);
	}

	/** Rutas propias -> link completo; links externos se devuelven tal cual. */
	public String resolverUrl(String guardado) {
		if (guardado == null || guardado.isBlank())
			return null;
		return esPropia(guardado) ? baseUrl + guardado : guardado;
	}

	private static String extensionSegunContenido(byte[] d) {
		if (d.length >= 3 && (d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF)
			return "jpg";
		if (d.length >= 8 && (d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G'
			&& d[4] == 0x0D && d[5] == 0x0A && d[6] == 0x1A && d[7] == 0x0A)
			return "png";
		if (d.length >= 6 && d[0] == 'G' && d[1] == 'I' && d[2] == 'F' && d[3] == '8')
			return "gif";
		if (d.length >= 12 && d[0] == 'R' && d[1] == 'I' && d[2] == 'F' && d[3] == 'F'
			&& d[8] == 'W' && d[9] == 'E' && d[10] == 'B' && d[11] == 'P')
			return "webp";
		return null;
	}
}
