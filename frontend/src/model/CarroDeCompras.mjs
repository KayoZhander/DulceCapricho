import { Api } from "../utils/Api.mjs";

export default class CarroDeCompras {
	static #items = [];

	static get items() { return this.#items; }

	static async cargarItems(usuarioId) {
		if (!usuarioId) {
			this.#items = [];
			return this.#items;
		}
		const items = await Api.carrito.listar(usuarioId);
		this.#items = items.map((item) => ({
			id: item.idProducto,
			nombre: item.nombreProducto,
			descripcion: item.descripcionProducto,
			categoria: item.categoria,
			precio: item.precioFinal,
			imagen: item.linkImagen,
			quantity: item.cantidad,
		}));
		return this.#items;
	}

	static async agregarItem(usuarioId, id, cantidad = 1) {
		if (!usuarioId || !id) throw new Error("Se requiere usuario y producto");
		for (let i = 0; i < cantidad; i++)
			await Api.carrito.agregar(usuarioId, id);
		return this.cargarItems(usuarioId);
	}

	static async eliminarItem(usuarioId, id, cantidad = 1) {
		if (!usuarioId || !id) throw new Error("Se requiere usuario y producto");
		for (let i = 0; i < cantidad; i++)
			await Api.carrito.eliminar(usuarioId, id);
		return this.cargarItems(usuarioId);
	}

	static async vaciarCarro(usuarioId) {
		if (!usuarioId) {
			this.#items = [];
			return;
		}
		await Api.carrito.vaciar(usuarioId);
		this.#items = [];
	}
}
