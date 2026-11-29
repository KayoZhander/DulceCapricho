// URL del backend. Se puede cambiar creando un archivo .env con VITE_API_URL=https://mi-servidor
export const API_URL = (import.meta.env?.VITE_API_URL ?? "http://localhost:8080").replace(/\/$/, "");

export class ErrorApi extends Error {
	constructor(mensaje, { status = 0, errores = null } = {}) {
		super(mensaje);
		this.name = "ErrorApi";
		this.status = status;
		this.errores = errores;
	}
}

/**
 * Llama al backend y retorna el JSON de la respuesta (o null si no trae cuerpo).
 * Si algo falla lanza un ErrorApi con un mensaje listo para mostrar al usuario.
 *
 * opciones: { metodo: "GET" | "POST" | "PUT" | "DELETE", json: objeto, formData: FormData }
 */
export async function peticion(ruta, { metodo = "GET", json, formData } = {}) {
	const opciones = { method: metodo, headers: {} };
	if (json !== undefined) {
		opciones.headers["Content-Type"] = "application/json";
		opciones.body = JSON.stringify(json);
	} else if (formData) {
		// no se define Content-Type: el navegador agrega el boundary del multipart
		opciones.body = formData;
	}

	let respuesta;
	try {
		respuesta = await fetch(API_URL + ruta, opciones);
	} catch {
		throw new ErrorApi("No se pudo conectar con el servidor. Inténtalo más tarde.");
	}

	if (!respuesta.ok) {
		let detalle = null;
		let errores = null;
		try {
			const problema = await respuesta.json();
			detalle = problema.detail ?? null;
			errores = problema.errores ?? null;
		} catch {
			// la respuesta de error no era JSON
		}
		throw new ErrorApi(detalle ?? `El servidor respondió con un error (${respuesta.status}).`, {
			status: respuesta.status,
			errores
		});
	}

	if (respuesta.status === 204)
		return null;
	return respuesta.json();
}
