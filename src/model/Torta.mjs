import { peticion } from "../utils/Api.mjs";

const TIPOS_IMAGEN = ["image/jpeg", "image/png", "image/webp", "image/gif"];
const MAX_BYTES_IMAGEN = 5 * 1024 * 1024;

class CategoriaTorta {
	static #categorias = {
		Frutales: "Frutales",
		Especiales: "Especiales",
		Individuales: "Individuales"
	};

	static get Frutales() { return this.#categorias.Frutales; }
	static get Especiales() { return this.#categorias.Especiales; }
	static get Individuales() { return this.#categorias.Individuales; }

	static get listaCategorias() { return Object.values(this.#categorias); }

	static esCategoria(categoria) {
		if (typeof categoria !== "string")
			throw new Error("'categoria' debe ser de tipo string");
		return this.#categorias[categoria] != null;
	}
}

/**
 * Producto del catálogo. Los datos viven en el backend (API de productos):
 * ya no se guardan en localStorage.
 *
 * Flujo típico:
 *   const tortas = await Torta.cargarCatalogo();
 *   const nueva = await new Torta({ nombre, descripcion, precio, categoria }).agregar();
 *   const editada = await nueva.actualizar({ precio: 17000 });
 *   await editada.subirImagen(archivo);
 *   await editada.eliminar();
 */
export default class Torta {
	static Categoria = CategoriaTorta;

	// copia en memoria del catálogo, se llena con Torta.cargarCatalogo()
	static tortas = [];

	// id es null mientras la torta no se ha guardado en el backend
	#id;
	constructor({
		id = null,
		nombre,
		descripcion,
		precio,
		categoria,
		imagen = "",
		descuento = 0,
		precioFinal = null
	}) {
		if (typeof id === "string")
			id = Number(id);
		if (typeof precio === "string")
			precio = Number(precio);
		if (imagen == null)
			imagen = "";

		if (id && typeof id !== "number")
			throw new Error("'id' debe ser de tipo númerico");
		else if (typeof nombre !== "string")
			throw new Error("'nombre' debe ser de tipo string");
		else if (typeof descripcion !== "string")
			throw new Error("'descripcion' debe ser de tipo string");
		else if (typeof precio !== "number")
			throw new Error("'precio' debe ser de tipo númerico");
		else if (typeof imagen !== "string")
			throw new Error("'imagen' debe ser de tipo string");
		else if (!CategoriaTorta.esCategoria(categoria))
			throw new Error(`la categoria no existe: ${categoria}`);

		this.#id = id ? id : null;
		this.nombre = nombre.trim();
		this.descripcion = descripcion.trim();
		this.precio = precio;
		this.categoria = categoria;
		this.imagen = imagen.trim();
		// promoción vigente: porcentaje y precio ya con el descuento aplicado (lo calcula el backend)
		this.descuento = Number(descuento) || 0;
		this.precioFinal = typeof precioFinal === "number" ? precioFinal : precio;
	}

	get id() { return this.#id; }

	toJSON() {
		return {
			id: this.#id,
			nombre: this.nombre,
			descripcion: this.descripcion,
			precio: this.precio,
			categoria: this.categoria,
			imagen: this.imagen,
			descuento: this.descuento,
			precioFinal: this.precioFinal
		};
	}

	#exigirId() {
		if (this.#id == null)
			throw new Error("la torta aún no se ha guardado en el catálogo");
	}

	// el backend solo recibe estos campos; la imagen se maneja con subirImagen() / quitarImagen()
	#datosParaBackend() {
		return {
			nombre: this.nombre,
			descripcion: this.descripcion,
			precio: this.precio,
			categoria: this.categoria
		};
	}

	// ---------- operaciones contra el backend ----------

	// crea la torta en el catalogo. Retorna la torta guardada (con su id)
	async agregar() {
		if (this.#id != null)
			throw new Error(`ya existe un item con el id: ${this.#id}`);
		const guardada = await peticion("/api/productos", { metodo: "POST", json: this.#datosParaBackend() });
		return new Torta(guardada);
	}

	// modifica nombre, descripcion, precio y/o categoria. Retorna la torta actualizada
	async actualizar(cambios = {}) {
		this.#exigirId();
		const base = this.#datosParaBackend();
		const datos = {
			nombre: String(cambios.nombre ?? base.nombre).trim(),
			descripcion: String(cambios.descripcion ?? base.descripcion).trim(),
			precio: Number(cambios.precio ?? base.precio),
			categoria: cambios.categoria ?? base.categoria
		};
		const guardada = await peticion(`/api/productos/${this.#id}`, { metodo: "PUT", json: datos });
		return new Torta(guardada);
	}

	async eliminar() {
		this.#exigirId();
		await peticion(`/api/productos/${this.#id}`, { metodo: "DELETE" });
		return true;
	}

	// sube una imagen (File) y reemplaza la anterior si existia. Retorna la torta actualizada
	async subirImagen(archivo) {
		this.#exigirId();
		const formData = new FormData();
		formData.append("archivo", archivo);
		const guardada = await peticion(`/api/productos/${this.#id}/imagen`, { metodo: "PUT", formData });
		return new Torta(guardada);
	}

	async quitarImagen() {
		this.#exigirId();
		const guardada = await peticion(`/api/productos/${this.#id}/imagen`, { metodo: "DELETE" });
		return new Torta(guardada);
	}

	// ---------- catalogo ----------

	static async cargarCatalogo() {
		const datos = await peticion("/api/productos");
		Torta.tortas = datos.map(d => new Torta(d));
		return Torta.tortas;
	}

	static contieneId(id) {
		if (typeof id !== "number")
			throw new Error("'id' debe ser de tipo númerico");
		return Torta.tortas.find(x => x.id === id) != null;
	}

	static porId(id) {
		if (typeof id !== "number")
			throw new Error("'id' debe ser de tipo númerico");
		return Torta.tortas.find(x => x.id === id);
	}

	// ---------- formulario del admin (lo usan Tortas.jsx y TortaItem.jsx) ----------

	// retorna un mensaje de error, o "" si la imagen es válida
	static validarImagen(archivo) {
		if (!TIPOS_IMAGEN.includes(archivo.type))
			return "Usa una imagen JPG, PNG, WEBP o GIF.";
		if (archivo.size > MAX_BYTES_IMAGEN)
			return "La imagen no puede pesar más de 5 MB.";
		return "";
	}

	static validarFormulario(form) {
		const errores = {};
		if (!String(form.nombre ?? "").trim()) errores.nombre = "El nombre es obligatorio.";
		if (!String(form.descripcion ?? "").trim()) errores.descripcion = "La descripción es obligatoria.";
		if (Number(form.precio ?? 0) <= 0) errores.precio = "El precio debe ser mayor a 0.";
		if (!CategoriaTorta.listaCategorias.includes(form.categoria)) errores.categoria = "Selecciona una categoría válida.";
		if (form.imagenArchivo) {
			const errorImagen = Torta.validarImagen(form.imagenArchivo);
			if (errorImagen) errores.imagen = errorImagen;
		}
		return errores;
	}

	/**
	 * Guarda el formulario del admin: crea la torta (torta = null) o modifica la existente,
	 * y despues sube o quita la imagen según lo que se haya elegido.
	 * Si los datos se guardan pero la imagen falla, no lanza error: lo informa en errorImagen.
	 * Retorna { torta, errorImagen }.
	 */
	static async guardarDesdeFormulario(torta, form) {
		const datos = {
			nombre: String(form.nombre ?? "").trim(),
			descripcion: String(form.descripcion ?? "").trim(),
			precio: Number(form.precio ?? 0),
			categoria: form.categoria
		};

		let guardada = torta
			? await torta.actualizar(datos)
			: await new Torta(datos).agregar();

		let errorImagen = null;
		try {
			if (form.imagenArchivo)
				guardada = await guardada.subirImagen(form.imagenArchivo);
			else if (form.quitarImagen && guardada.imagen)
				guardada = await guardada.quitarImagen();
		} catch (e) {
			errorImagen = e.message;
		}
		return { torta: guardada, errorImagen };
	}
}
