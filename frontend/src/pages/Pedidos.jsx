import { useContext, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import Boton from "../components/Botones";
import Titulo from "../components/Titulo";
import { UsuarioContext } from "../contexts/AuthContext";
import Pedido from "../model/Pedido.mjs";
import "../styles/tortas.css";

function formatFecha(fecha) {
	if (!fecha) return "Sin fecha";
	const fechaObj = new Date(fecha);
	if (Number.isNaN(fechaObj.getTime())) return fecha;
	return fechaObj.toLocaleDateString("es-CL", {
		day: "2-digit",
		month: "2-digit",
		year: "numeric",
	});
}

function estadoClase(estado) {
	return `estado-${String(estado)
		.normalize("NFD")
		.replace(/[\u0300-\u036f]/g, "")
		.replace(/\s+/g, "-")}`;
}

export default function Pedidos() {
	const navigate = useNavigate();
	const { usuario } = useContext(UsuarioContext);
	const [filtro, setFiltro] = useState("todos");
	const [listaPedidos, setListaPedidos] = useState([]);

	useEffect(() => {
		const cargar = async () => {
			const pedidos = usuario
				? await Pedido.porUsuarioId(usuario.id)
				: await Pedido.listar();
			setListaPedidos(pedidos);
		};
		cargar().catch(() => setListaPedidos([]));
	}, [usuario]);

	const pedidos = filtro === "todos" ? listaPedidos : listaPedidos.filter((pedido) => pedido.estado === filtro);

	return (<>
		<div className="page-padding">
			<Titulo titulo="Mis pedidos" subtitulo="Revisa tus compras y el estado de cada pedido." />

			<section className="pedidos-toolbar alt-bg">
				<div className="toolbar-group">
					<label htmlFor="filtro-estado">Filtrar por estado</label>
					<select id="filtro-estado" value={filtro} onChange={(e) => setFiltro(e.target.value)}>
						<option value="todos">Todos</option>
						<option value="pendiente">Pendiente</option>
						<option value="confirmado">Confirmado</option>
						<option value="en preparación">En preparación</option>
						<option value="enviado">Enviado</option>
						<option value="entregado">Entregado</option>
						<option value="cancelado">Cancelado</option>
					</select>
				</div>
			</section>

			<section className="pedidos-lista" aria-live="polite">
				{pedidos.length ? (
					pedidos.map((pedido) => (
						<article key={pedido.id} className="pedido-card">
							<div className="pedido-top">
								<h2>Pedido #{pedido.id}</h2>
								<span className={`estado-badge ${estadoClase(pedido.estado)}`}>{pedido.estado}</span>
							</div>

							<div className="pedido-grid">
								<div className="meta-block">
									<span className="meta-label">Fecha</span>
									<span className="meta-value">{formatFecha(pedido.fechaPedido)}</span>
								</div>
								<div className="meta-block">
									<span className="meta-label">Entrega</span>
									<span className="meta-value">{pedido.tipoEntrega === "despacho" ? "Domicilio" : "Retiro"}</span>
								</div>
								<div className="meta-block">
									<span className="meta-label">Fecha entrega</span>
									<span className="meta-value">{formatFecha(pedido.fechaEntrega)}</span>
								</div>
								<div className="meta-block">
									<span className="meta-label">Horario</span>
									<span className="meta-value">{pedido.horarioEntrega || "Por confirmar"}</span>
								</div>
							</div>

							<ul className="pedido-items">
								{pedido.items.map((item) => (
									<li key={`${pedido.id}-${item.id}`}>
										<span className="item-name">{item.nombre} x {item.quantity}</span>
										<span className="item-total">${(Number(item.precio) * Number(item.quantity)).toLocaleString("es-CL")}</span>
									</li>
								))}
							</ul>

							<div className="pedido-footer">
								<div>
									<strong>Pago:</strong> {pedido.metodoPago === "transferencia" ? "Transferencia" : "Webpay"} · {pedido.tipoEntrega === "despacho" ? pedido.direccion : "Retiro en tienda"}
								</div>
								<div className="pedido-total">
									<strong>Total: ${Number(pedido.total || 0).toLocaleString("es-CL")}</strong>
								</div>
							</div>
						</article>
					))
				) : (
					<div className="empty-state">
						<p>No tienes pedidos con este filtro.</p>
					</div>
				)}
			</section>
		</div>
	</>);
}
