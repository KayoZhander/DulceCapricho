const API_URL = "http://localhost:8083/api/pedidos";

export async function crearPedidoBackend(datosPedido) {
  const response = await fetch(API_URL, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(datosPedido),
  });

  if (!response.ok) {
    const errorTexto = await response.text();
    throw new Error(errorTexto || "Error al crear el pedido en el servidor");
  }

  return await response.json();
}

export async function obtenerPedidosBackend(usuarioId) {
  const response = await fetch(`${API_URL}/usuario/${usuarioId}`, {
    method: "GET",
    headers: {
      "Content-Type": "application/json",
    },
  });

  if (!response.ok) {
    throw new Error("Error al obtener los pedidos del usuario");
  }

  return await response.json();
}