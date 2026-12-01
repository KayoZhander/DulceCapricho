const API = {
	productos: import.meta.env.VITE_PRODUCTOS_URL ?? "http://localhost:8082",
	usuarios: import.meta.env.VITE_USUARIOS_URL ?? "http://localhost:8081",
	pedidos: import.meta.env.VITE_PEDIDOS_URL ?? "http://localhost:8083",
};

async function request(url, options = {}) {
	const response = await fetch(url, {
		...options,
		headers: {
			...(options.body ? { "Content-Type": "application/json" } : {}),
			...(options.headers ?? {}),
		},
	});

	if (!response.ok) {
		let message = `Error HTTP ${response.status}`;
		try {
			const body = await response.json();
			message = body.message ?? body.error ?? message;
		} catch {}
		throw new Error(message);
	}

	if (response.status === 204) return null;
	const text = await response.text();
	return text ? JSON.parse(text) : null;
}

export const Api = {
	API,
	request,
	productos: {
		listar: (categoria) => request(`${API.productos}/api/productos${categoria ? `?categoria=${encodeURIComponent(categoria)}` : ""}`),
		obtener: (id) => request(`${API.productos}/api/productos/${id}`),
		crear: (producto) => request(`${API.productos}/api/productos`, { method: "POST", body: JSON.stringify(producto) }),
		actualizar: (id, producto) => request(`${API.productos}/api/productos/${id}`, { method: "PUT", body: JSON.stringify(producto) }),
		eliminar: (id) => request(`${API.productos}/api/productos/${id}`, { method: "DELETE" }),
	},
	usuarios: {
		listar: () => request(`${API.usuarios}/api/usuarios`),
		obtener: (id) => request(`${API.usuarios}/api/usuarios/${id}`),
		registrar: (usuario) => request(`${API.usuarios}/api/usuarios`, { method: "POST", body: JSON.stringify(usuario) }),
		actualizar: (id, usuario) => request(`${API.usuarios}/api/usuarios/${id}`, { method: "PUT", body: JSON.stringify(usuario) }),
		eliminar: (id) => request(`${API.usuarios}/api/usuarios/${id}`, { method: "DELETE" }),
	},
	carrito: {
		listar: (idUsuario) => request(`${API.usuarios}/api/carrito/usuarios/${idUsuario}`),
		agregar: (idUsuario, idProducto) => request(`${API.usuarios}/api/carrito/usuarios/${idUsuario}/productos/${idProducto}`, { method: "POST" }),
		obtener: (idUsuario, idProducto) => request(`${API.usuarios}/api/carrito/usuarios/${idUsuario}/productos/${idProducto}`),
		eliminar: (idUsuario, idProducto) => request(`${API.usuarios}/api/carrito/usuarios/${idUsuario}/productos/${idProducto}`, { method: "DELETE" }),
		vaciar: (idUsuario) => request(`${API.usuarios}/api/carrito/usuarios/${idUsuario}`, { method: "DELETE" }),
	},
	pedidos: {
		listar: () => request(`${API.pedidos}/api/pedidos`),
		listarUsuario: (idUsuario) => request(`${API.pedidos}/api/pedidos/usuario/${idUsuario}`),
		obtener: (id) => request(`${API.pedidos}/api/pedidos/${id}`),
		crear: (pedido) => request(`${API.pedidos}/api/pedidos`, { method: "POST", body: JSON.stringify(pedido) }),
		actualizarEstado: (id, estado) => request(`${API.pedidos}/api/pedidos/${id}/estado`, { method: "PATCH", body: JSON.stringify({ estado }) }),
	},
	codigos: {
		obtenerUsuario: (idUsuario) => request(`${API.usuarios}/api/codigos-recuperacion/usuarios/${idUsuario}`),
		generar: (idUsuario) => request(`${API.usuarios}/api/codigos-recuperacion/usuarios/${idUsuario}`, { method: "POST" }),
		validar: (idUsuario, codigo) => request(`${API.usuarios}/api/codigos-recuperacion/usuarios/${idUsuario}/validar?codigo=${encodeURIComponent(codigo)}`, { method: "POST" }),
		eliminar: (idUsuario) => request(`${API.usuarios}/api/codigos-recuperacion/usuarios/${idUsuario}`, { method: "DELETE" }),
	},
	admins: {
		listar: () => request(`${API.usuarios}/api/admins`),
		obtener: (id) => request(`${API.usuarios}/api/admins/${id}`),
	},
};
