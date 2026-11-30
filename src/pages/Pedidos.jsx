import { useContext, useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { UsuarioContext } from "../contexts/AuthContext";
import { obtenerPedidosBackend } from "../services/pedidoApi";
import PedidoItem from "../components/PedidoItem";
import Titulo from "../components/Titulo";
import Boton from "../components/Botones";
import "../styles/tortas.css";

export default function Pedidos() {
	const navigate = useNavigate();
	const location = useLocation();
	const { usuario } = useContext(UsuarioContext);

	const [pedidos, setPedidos] = useState([]);
	const [cargando, setCargando] = useState(true);
	const [error, setError] = useState(null);

	const pedidoConfirmado = location.state?.pedidoConfirmado;

	useEffect(() => {
		let activo = true;

		async function cargarPedidos() {
			setCargando(true);
			setError(null);
			try {
				const usuarioId = usuario?.id ? Number(usuario.id) : 1;
				const lista = await obtenerPedidosBackend(usuarioId);
				if (activo) {
					setPedidos(Array.isArray(lista) ? lista : []);
				}
			} catch (err) {
				console.error("Error al cargar pedidos desde backend:", err);
				if (activo) {
					setError("No se pudieron cargar los pedidos desde el servidor.");
				}
			} finally {
				if (activo) setCargando(false);
			}
		}

		cargarPedidos();
		return () => { activo = false; };
	}, [usuario]);

	return (
		<div className="page-padding container">
			<Titulo titulo="Mis pedidos" subtitulo="Revisa el estado y detalle de tus compras." />

			{pedidoConfirmado && (
				<div className="info-pago" style={{ marginBottom: "1.5rem" }}>
					<p><strong>¡Pedido #{pedidoConfirmado.id} confirmado con éxito!</strong></p>
				</div>
			)}

			{cargando ? (
				<p>Cargando pedidos...</p>
			) : error ? (
				<div className="empty-state">
					<p role="alert" style={{ color: "var(--danger)" }}>{error}</p>
				</div>
			) : !pedidos.length ? (
				<div className="empty-state">
					<p className="vacio-mensaje">Aún no tienes pedidos registrados.</p>
					<Boton onClick={() => navigate("/tortas")}>Ver tortas</Boton>
				</div>
			) : (
				<div className="pedidos-lista">
					{pedidos.map(pedido => (
						<PedidoItem key={pedido.id} pedido={pedido} />
					))}
				</div>
			)}
		</div>
	);
}