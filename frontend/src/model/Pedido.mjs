import { Api } from "../utils/Api.mjs";

export default class Pedido {
	static Estados = {
		PENDIENTE: "pendiente",
		CONFIRMADO: "confirmado",
		EN_PREPARACION: "en preparación",
		ENVIADO: "enviado",
		ENTREGADO: "entregado",
		CANCELADO: "cancelado",
	};

	static pedidos = [];

	constructor({
		id = null,
		usuarioId = null,
		usuarioCorreo = "",
		nombreCliente = "",
		correo = "",
		telefono = "",
		tipoEntrega = "retiro",
		direccion = "",
		fechaEntrega = "",
		horarioEntrega = "",
		metodoPago = "webpay",
		items = [],
		total = 0,
		estado = Pedido.Estados.PENDIENTE,
		fechaPedido = new Date().toISOString(),
	}) {
		if (id != null && typeof id === "string")
			id = Number(id);
		if (id != null && (!Number.isInteger(id) || id <= 0))
			throw new Error("'id' debe ser un número entero positivo");
		if (usuarioId != null && typeof usuarioId !== "number")
			throw new Error("'usuarioId' debe ser de tipo númerico");
		if (!Array.isArray(items))
			throw new Error("'items' debe ser un arreglo");
		if (typeof nombreCliente !== "string")
			throw new Error("'nombreCliente' debe ser de tipo string");
		if (typeof correo !== "string")
			throw new Error("'correo' debe ser de tipo string");
		if (typeof telefono !== "string")
			throw new Error("'telefono' debe ser de tipo string");
		if (typeof tipoEntrega !== "string")
			throw new Error("'tipoEntrega' debe ser de tipo string");
		if (typeof direccion !== "string")
			throw new Error("'direccion' debe ser de tipo string");
		if (typeof fechaEntrega !== "string")
			throw new Error("'fechaEntrega' debe ser de tipo string");
		if (typeof horarioEntrega !== "string")
			throw new Error("'horarioEntrega' debe ser de tipo string");
		if (typeof metodoPago !== "string")
			throw new Error("'metodoPago' debe ser de tipo string");
		if (typeof total !== "number")
			throw new Error("'total' debe ser de tipo numerico");
		if (typeof fechaPedido !== "string")
			throw new Error("'fechaPedido' debe ser de tipo string");

		this.id = id ?? Pedido.generarId();
		this.usuarioId = usuarioId;
		this.usuarioCorreo = String(usuarioCorreo || correo || "").trim();
		this.nombreCliente = nombreCliente.trim();
		this.correo = correo.trim();
		this.telefono = telefono.trim();
		this.tipoEntrega = tipoEntrega === "despacho" ? "despacho" : "retiro";
		this.direccion = direccion.trim();
		this.fechaEntrega = fechaEntrega;
		this.horarioEntrega = horarioEntrega;
		this.metodoPago = metodoPago === "transferencia" ? "transferencia" : "webpay";
		this.items = items.map((item) => ({
			id: Number(item.id),
			nombre: String(item.nombre ?? "").trim(),
			precio: Number(item.precio ?? 0),
			quantity: Number(item.quantity ?? 1),
		}));
		this.total = Number(total) || this.items.reduce((sum, item) => sum + Number(item.precio) * Number(item.quantity), 0);
		this.estado = Object.values(Pedido.Estados).includes(estado) ? estado : Pedido.Estados.PENDIENTE;
		this.fechaPedido = fechaPedido;
	}

	static generarId() {
		for (let i = 1; ; i++)
			if (i > Pedido.pedidos.length || Pedido.pedidos[i - 1]?.id !== i)
				return i;
	}

	static async cargarPedidos(usuarioId = null) {
		const pedidos = usuarioId != null
			? await Api.pedidos.listarUsuario(usuarioId)
			: await Api.pedidos.listar();
		Pedido.pedidos = pedidos.map((pedido) => Pedido.desdeRespuesta(pedido));
		return Pedido.pedidos;
	}

	static desdeRespuesta(pedido) {
		const estadoMap = {
			PENDIENTE: Pedido.Estados.PENDIENTE,
			PAGADO: Pedido.Estados.CONFIRMADO,
			EN_PREPARACION: Pedido.Estados.EN_PREPARACION,
			EN_CAMINO: Pedido.Estados.ENVIADO,
			ENTREGADO: Pedido.Estados.ENTREGADO,
			CANCELADO: Pedido.Estados.CANCELADO,
		};
		return new Pedido({
			id: pedido.id,
			usuarioId: pedido.usuarioId,
			direccion: pedido.direccionEntrega,
			items: (pedido.detalles ?? []).map((detalle) => ({
				id: detalle.productoId,
				nombre: detalle.nombreProducto,
				precio: Number(detalle.precioUnitario),
				quantity: detalle.cantidad,
			})),
			total: Number(pedido.total ?? 0),
			estado: estadoMap[pedido.estado] ?? Pedido.Estados.PENDIENTE,
			fechaPedido: pedido.fechaPedido,
		});
	}

	static async listar(usuarioId = null) {
		await Pedido.cargarPedidos(usuarioId);
		return [...Pedido.pedidos].sort((a, b) => new Date(b.fechaPedido) - new Date(a.fechaPedido));
	}

	static async porId(id) {
		const pedido = await Api.pedidos.obtener(id);
		return Pedido.desdeRespuesta(pedido);
	}

	static async porUsuarioId(usuarioId) {
		await Pedido.cargarPedidos(usuarioId);
		return [...Pedido.pedidos];
	}

	static async registrar(datosPedido) {
		const creado = await Api.pedidos.crear({
			usuarioId: datosPedido.usuarioId,
			direccionEntrega: datosPedido.direccion,
			observaciones: datosPedido.observaciones ?? datosPedido.tipoEntrega,
		});
		const pedido = Pedido.desdeRespuesta(creado);
		Pedido.pedidos.push(pedido);
		return pedido;
	}

	static async cambiarEstado(id, estado) {
		const estadoBackend = {
			[Pedido.Estados.PENDIENTE]: "PENDIENTE",
			[Pedido.Estados.CONFIRMADO]: "PAGADO",
			[Pedido.Estados.EN_PREPARACION]: "EN_PREPARACION",
			[Pedido.Estados.ENVIADO]: "EN_CAMINO",
			[Pedido.Estados.ENTREGADO]: "ENTREGADO",
			[Pedido.Estados.CANCELADO]: "CANCELADO",
		}[estado];
		if (!estadoBackend) return null;
		const actualizado = await Api.pedidos.actualizarEstado(id, estadoBackend);
		return Pedido.desdeRespuesta(actualizado);
	}

	toJSON() {
		return {
			id: this.id,
			usuarioId: this.usuarioId,
			usuarioCorreo: this.usuarioCorreo,
			nombreCliente: this.nombreCliente,
			correo: this.correo,
			telefono: this.telefono,
			tipoEntrega: this.tipoEntrega,
			direccion: this.direccion,
			fechaEntrega: this.fechaEntrega,
			horarioEntrega: this.horarioEntrega,
			metodoPago: this.metodoPago,
			items: this.items,
			total: this.total,
			estado: this.estado,
			fechaPedido: this.fechaPedido,
		};
	}
}
