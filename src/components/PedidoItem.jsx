import Pedido from "../model/Pedido.mjs";
import { formatearFecha, formatearPrecio } from "../utils/formato.mjs";

export default function PedidoItem({ pedido }) {
	// Soporta tanto el estado de Spring Boot (PENDIENTE, ENTREGADO, etc.) como el de Pedido.mjs
	const infoEstado = Pedido.Estado.info(pedido.estado?.toLowerCase?.() ?? pedido.estado);
	const estado = infoEstado?.etiqueta
		? infoEstado
		: { etiqueta: pedido.estado || "Pendiente", clase: "estado-pendiente" };

	// Tu backend devuelve "detalles", el modelo local usaba "productos"
	const productos = Array.isArray(pedido.detalles)
		? pedido.detalles
		: Array.isArray(pedido.productos)
			? pedido.productos
			: [];

	const fechaMostrar = pedido.fechaPedido
		? formatearFecha(pedido.fechaPedido.split("T")[0])
		: formatearFecha(pedido.fechaEntrega);

	return (
		<article className="pedido-card">
			<div className="pedido-top">
				<h2>Pedido #{pedido.id}</h2>
				<span className={`estado-badge ${estado.clase}`}>{estado.etiqueta}</span>
			</div>

			<div className="pedido-grid">
				<div className="meta-block">
					<span className="meta-label">Usuario / Cliente</span>
					<span className="meta-value">
						{pedido.cliente || (pedido.usuarioId ? `Usuario #${pedido.usuarioId}` : "Cliente")}
					</span>
				</div>
				<div className="meta-block">
					<span className="meta-label">Entrega</span>
					<span className="meta-value">{pedido.direccionEntrega || pedido.tipoEntrega || "Sin información"}</span>
				</div>
				<div className="meta-block">
					<span className="meta-label">Fecha</span>
					<span className="meta-value">{fechaMostrar || "Sin fecha"}</span>
				</div>
				<div className="meta-block">
					<span className="meta-label">Detalle / Horario</span>
					<span className="meta-value">{pedido.observaciones || pedido.horaEntrega || "Sin observaciones"}</span>
				</div>
			</div>

			<ul className="pedido-items">
				{productos.length ? productos.map((item, i) => {
					const nombre = item.nombreProducto || item.nombre || `Producto #${item.productoId ?? i + 1}`;
					const cantidad = Number(item.cantidad) || 1;
					const precioUnitario = Number(item.precioUnitario ?? item.precio) || 0;
					const subtotal = Number(item.subtotal) || (precioUnitario * cantidad);

					return (
						<li key={`${item.id ?? nombre}-${i}`}>
							<span className="item-name">{nombre} x{cantidad}</span>
							<span className="item-total">{formatearPrecio(subtotal)}</span>
						</li>
					);
				}) : (
					<li><span className="item-name">Sin productos registrados</span></li>
				)}
			</ul>

			<div className="pedido-footer">
				<div className="pedido-total">
					<strong>Total:</strong> {formatearPrecio(pedido.total)}
				</div>
				<div className="meta-value">
					{pedido.metodoPago ? Pedido.MetodoPago.etiqueta(pedido.metodoPago) : "Pedido registrado"}
				</div>
			</div>
		</article>
	);
}