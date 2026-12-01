import { useContext, useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import CuadroInput from "../components/CuadroInput";
import PopupDialogo from "../components/PopupDialogo";
import Titulo from "../components/Titulo";
import { UsuarioContext } from "../contexts/AuthContext";
import { CarroContext } from "../contexts/CarroContext";
import Pedido from "../model/Pedido.mjs";
import { validarFormatoCorreo } from "../utils/Validacion.mjs";
import "../styles/checkout.css";

function construirFormulario(usuario) {
	const nombreCompleto = usuario
		? [usuario.pnombre, usuario.snombre, usuario.apaterno, usuario.amaterno].filter(Boolean).join(" ").trim()
		: "";

	return {
		nombre: nombreCompleto,
		correo: usuario?.correo ?? "",
		telefono: usuario?.telefono ?? "",
		tipoEntrega: "retiro",
		direccion: "",
		fecha: "",
		hora: "",
		metodoPago: "webpay",
	};
}

const nombreAsciiRegex = /^[\x00-\x7F]+$/;

export default function Checkout() {
	const navigate = useNavigate();
	const { usuario } = useContext(UsuarioContext);
	const { carro, vaciarCarritoSilencioso } = useContext(CarroContext);
	const [form, setForm] = useState(() => construirFormulario(usuario));
	const [errores, setErrores] = useState({});
	const [confirmacionOpen, setConfirmacionOpen] = useState(false);

	useEffect(() => {
		if (!carro.items.length)
			navigate("/carro");
	}, [carro.items.length, navigate]);

	useEffect(() => {
		if (!usuario) return;

		const datosUsuario = construirFormulario(usuario);
		setForm((prev) => ({
			...datosUsuario,
			...prev,
			nombre: prev.nombre || datosUsuario.nombre,
			correo: prev.correo || datosUsuario.correo,
			telefono: prev.telefono || datosUsuario.telefono,
		}));
	}, [usuario]);

	const total = useMemo(() => carro.total, [carro.total]);

	function onChange(e) {
		const { name, value } = e.target;
		setForm((prev) => ({ ...prev, [name]: value }));
		if (errores[name])
			setErrores((prev) => ({ ...prev, [name]: "" }));
	}

	function validarFormulario() {
		const validacion = {};
		const nombre = String(form.nombre ?? "").trim();
		const correo = String(form.correo ?? "").trim();
		const telefono = String(form.telefono ?? "").trim();
		const direccion = String(form.direccion ?? "").trim();

		if (!nombre)
			validacion.nombre = "Este campo es obligatorio.";
		else if (!nombreAsciiRegex.test(nombre))
			validacion.nombre = "El nombre solo puede contener caracteres ASCII.";
		if (!correo)
			validacion.correo = "Este campo es obligatorio.";
		else if (!validarFormatoCorreo(correo))
			validacion.correo = "El correo no es válido.";
		if (!telefono)
			validacion.telefono = "Este campo es obligatorio.";
		else if (!/^\+?[0-9\s\-]{8,15}$/.test(telefono))
			validacion.telefono = "El teléfono no es válido.";
		if (form.tipoEntrega === "despacho" && !direccion)
			validacion.direccion = "Este campo es obligatorio.";
		if (!form.fecha)
			validacion.fecha = "Este campo es obligatorio.";
		if (!form.hora)
			validacion.hora = "Este campo es obligatorio.";

		return validacion;
	}

	async function onSubmit(e) {
		e.preventDefault();
		if (!carro.items.length)
			return navigate("/carro");

		const erroresNuevos = validarFormulario();
		setErrores(erroresNuevos);
		if (Object.keys(erroresNuevos).length > 0)
			return;

		if (!usuario?.id) {
			setErrores({ correo: "Debes iniciar sesión para generar un pedido." });
			return;
		}

		try {
			await Pedido.registrar({
				usuarioId: usuario.id,
				direccion: form.direccion,
				tipoEntrega: form.tipoEntrega,
			});
			setConfirmacionOpen(true);
		} catch (error) {
			setErrores({ correo: error.message });
		}
	}

	function navegarConCarroVaciado(destino) {
		setConfirmacionOpen(false);
		setTimeout(() => {
			vaciarCarritoSilencioso();
			navigate(destino);
		}, 0);
	}

	return (<>
		<div className="page-padding container">
			<Titulo titulo="Finalizar compra" subtitulo="Completa tus datos para confirmar la compra." />
			<div className="checkout-grid">
				<form id="checkout-form" className="alt-bg checkout-form" onSubmit={onSubmit}>
					<h3>1. Datos Personales</h3>
					<CuadroInput
						required
						nameId="nombre"
						label="Nombre completo"
						placeholder="Ej. María González"
						value={form.nombre}
						onChange={onChange}
						error={errores.nombre ?? ""}
						setError={(msg) => setErrores((prev) => ({ ...prev, nombre: msg }))}
						onInput={() => setErrores((prev) => ({ ...prev, nombre: "" }))}
						validaciones={[
							[v => v.trim().length > 0, "Este campo es obligatorio."],
							[v => nombreAsciiRegex.test(v.trim()), "No puedes usar números ni caracteres especiales."],
						]}
					/>

					<div className="form-row">
						<div className="form-group">
							<CuadroInput
								required
								nameId="correo"
								label="Correo electrónico"
								placeholder="correo@ejemplo.com"
								value={form.correo}
								onChange={onChange}
								error={errores.correo ?? ""}
								setError={(msg) => setErrores((prev) => ({ ...prev, correo: msg }))}
								onInput={() => setErrores((prev) => ({ ...prev, correo: "" }))}
								validaciones={[[v => validarFormatoCorreo(v), "El correo no es válido."]]}
							/>
						</div>
						<div className="form-group">
							<CuadroInput
								required
								nameId="telefono"
								label="Teléfono"
								placeholder="+56 9 1234 5678"
								value={form.telefono}
								onChange={onChange}
								error={errores.telefono ?? ""}
								setError={(msg) => setErrores((prev) => ({ ...prev, telefono: msg }))}
								onInput={() => setErrores((prev) => ({ ...prev, telefono: "" }))}
								validaciones={[[v => /^\+?[0-9\s\-]{8,15}$/.test(v.trim()), "El teléfono no es válido."]]}
							/>
						</div>
					</div>

					<h3>2. Tipo de Entrega</h3>
					<div className="form-group" style={{ marginBottom: "0.9rem" }}>
						<label htmlFor="tipo-entrega">Modalidad</label>
						<select
							id="tipo-entrega"
							name="tipoEntrega"
							required
							value={form.tipoEntrega}
							onChange={onChange}
						>
							<option value="retiro">Retiro en Tienda</option>
							<option value="despacho">Despacho a Domicilio</option>
						</select>
					</div>

					{form.tipoEntrega === "despacho" && (
						<CuadroInput
							required
							nameId="direccion"
							label="Dirección de envío"
							placeholder="Calle, Número, Comuna"
							value={form.direccion}
							onChange={onChange}
							error={errores.direccion ?? ""}
							setError={(msg) => setErrores((prev) => ({ ...prev, direccion: msg }))}
							onInput={() => setErrores((prev) => ({ ...prev, direccion: "" }))}
							validaciones={[[v => v.trim().length > 0, "Este campo es obligatorio."]]}
						/>
					)}

					<div className="form-row">
						<div className="form-group">
							<label htmlFor="fecha-entrega">Fecha</label>
							<input
								type="date"
								id="fecha-entrega"
								name="fecha"
								required
								value={form.fecha}
								onChange={onChange}
								style={errores.fecha ? { border: "1px solid var(--danger)" } : {}}
							/>
							{errores.fecha && <small style={{ color: "var(--danger)", marginTop: "0.35rem" }}>{errores.fecha}</small>}
						</div>
						<div className="form-group">
							<label htmlFor="hora-entrega">Rango horario</label>
							<select
								id="hora-entrega"
								name="hora"
								required
								value={form.hora}
								onChange={onChange}
								style={errores.hora ? { border: "1px solid var(--danger)" } : {}}
							>
								<option value="">Seleccione un Horario</option>
								<option value="10:00 - 12:00">10:00 - 12:00 hrs</option>
								<option value="12:00 - 14:00">12:00 - 14:00 hrs</option>
								<option value="15:00 - 18:00">15:00 - 18:00 hrs</option>
								<option value="19:00 - 20:00">19:00 - 20:00 hrs</option>
							</select>
							{errores.hora && <small style={{ color: "var(--danger)", marginTop: "0.35rem" }}>{errores.hora}</small>}
						</div>
					</div>

					<h3>3. Método de Pago</h3>
					<div className="metodos-pago">
						<label className="metodo-card">
							<input type="radio" name="metodoPago" value="webpay" checked={form.metodoPago === "webpay"} onChange={onChange} />
							<span>Webpay / Tarjeta (Débito-Crédito)</span>
						</label>
						<label className="metodo-card">
							<input type="radio" name="metodoPago" value="transferencia" checked={form.metodoPago === "transferencia"} onChange={onChange} />
							<span>Transferencia Electrónica</span>
						</label>
					</div>

					{form.metodoPago === "transferencia" && (
						<div className="info-pago" style={{ marginTop: "10px", marginBottom: "18px" }}>
							<p><strong>Datos Banco:</strong> Banco Estado | Cuenta Corriente | Nº 12345678 | RUT: 76.543.210-K | pago@dulcecapricho.cl</p>
						</div>
					)}

					<button type="submit" className="btn">Simular Pago y Confirmar Pedido</button>
				</form>

				<div className="alt-bg checkout-resumen">
					<h3>Resumen de la Compra</h3>
					<ul className="resumen-lista">
						{carro.items.map((item) => (
							<li key={item.id}>
								<span>{item.nombre} x {item.quantity}</span>
								<strong>${(Number(item.precio) * Number(item.quantity)).toLocaleString("es-CL")}</strong>
							</li>
						))}
					</ul>
					<hr />
					<div className="resumen-total">
						<span style={{ fontWeight: 700 }}>Total a pagar:</span>
						<strong>${Number(total || 0).toLocaleString("es-CL")}</strong>
					</div>
				</div>
			</div>
		</div>

		<PopupDialogo
			open={confirmacionOpen}
			title="Pago confirmado"
			onClose={(e) => e.preventDefault()}
		>
			<p className="dialog-message">Tu pedido fue realizado correctamente y queda registrado en la sección de pedidos.</p>
			<div className="dialog-actions">
				<button
					type="button"
					className="btn btn-secondary dialog-button"
					onClick={() => navegarConCarroVaciado("/carro")}
				>
					Volver al carrito
				</button>
				<button
					type="button"
					className="btn dialog-button"
					onClick={() => navegarConCarroVaciado("/pedidos")}
				>
					Ir a pedidos
				</button>
			</div>
		</PopupDialogo>
	</>);
}
