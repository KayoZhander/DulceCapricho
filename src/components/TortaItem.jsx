import { useContext, useState } from "react";
import { CarroContext } from "../contexts/CarroContext";
import Torta from "../model/Torta.mjs";
import PopupDialogo from "./PopupDialogo";
import { useNavigate } from "react-router-dom";
import { UsuarioContext } from "../contexts/AuthContext";
import Usuario from "../model/Usuario.mjs";
import PopupConfirmar from "./PopupConfirmar";
import PopupEditarTorta from "./PopupEditarTorta";

const formularioBase = (torta) => ({
	nombre: torta?.nombre ?? "",
	descripcion: torta?.descripcion ?? "",
	precio: torta?.precio ?? 0,
	imagen: torta?.imagen ?? "",
	imagenArchivo: null,
	quitarImagen: false,
	categoria: torta?.categoria ?? Torta.Categoria.Frutales,
});

// onCambio: se llama después de guardar o eliminar para que la lista se vuelva a pedir al backend
export default function TortaItem({ torta, onCambio }) {
	if (!(torta instanceof Torta))
		throw new Error("item no es de tipo 'torta'");

	const navigate = useNavigate();
	const { usuario } = useContext(UsuarioContext);
	const { agregarItem } = useContext(CarroContext);
	const [agregado, setAgregado] = useState(false);
	const [ocurrio, setOcurrioError] = useState(false);
	const [eliminarAviso, setEliminarAviso] = useState(false);
	const [editOpen, setEditOpen] = useState(false);
	const [form, setForm] = useState(formularioBase(torta));
	const [errors, setErrors] = useState({});
	const [guardando, setGuardando] = useState(false);
	const [aviso, setAviso] = useState("");

	function abrirEditor() {
		setForm(formularioBase(torta));
		setErrors({});
		setEditOpen(true);
	}

	function cerrarEditor() {
		setEditOpen(false);
		setErrors({});
		setForm(formularioBase(torta));
	}

	async function guardarCambios() {
		const erroresNuevos = Torta.validarFormulario(form);
		setErrors(erroresNuevos);
		if (Object.keys(erroresNuevos).length > 0)
			return;

		setGuardando(true);
		try {
			const { errorImagen } = await Torta.guardarDesdeFormulario(torta, form);
			cerrarEditor();
			await onCambio?.();
			if (errorImagen)
				setAviso(`Los datos se guardaron, pero la imagen no se pudo actualizar: ${errorImagen}`);
		} catch (e) {
			setAviso(e.message);
		} finally {
			setGuardando(false);
		}
	}

	async function eliminarTorta() {
		setEliminarAviso(false);
		setGuardando(true);
		try {
			await torta.eliminar();
			cerrarEditor();
			await onCambio?.();
		} catch (e) {
			setAviso(e.message);
		} finally {
			setGuardando(false);
		}
	}

	function agregarAlCarrito() {
		try {
			// al carro va el precio ya con la promoción vigente; se guarda el original para mostrarlo tachado
			agregarItem({
				id: torta.id,
				nombre: torta.nombre,
				descripcion: torta.descripcion,
				categoria: torta.categoria,
				imagen: torta.imagen,
				precio: torta.precioFinal,
				precioOriginal: torta.precio,
				descuento: torta.descuento,
			});
			setAgregado(true);
		} catch {
			setOcurrioError(true);
		}
	}

	const esAdmin = usuario && usuario.rol === Usuario.Rol.Admin;
	const botonTexto = esAdmin ? "Editar producto" : "Añadir al Carrito";
	const tieneDescuento = torta.descuento > 0;

	return (<>
		<article key={torta.id} className="pedido-card" style={{ display: "flex", flexDirection: "column" }}>
			<div style={{
				width: "100%",
				height: "200px",
				borderRadius: "12px",
				overflow: "hidden",
				marginBottom: "14px",
				background: "var(--cream)"
			}}>
				<img
					src={torta.imagen || "https://placehold.co/300x300?text=Dulce+Capricho"}
					alt={torta.nombre}
					style={{ width: "100%", height: "100%", objectFit: "cover" }}
				/>
			</div>
			<div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "8px", gap: "8px" }}>
				<span style={{ display: "flex", gap: "6px", flexWrap: "wrap" }}>
					<span className="estado-badge estado-en-preparacion">{torta.categoria}</span>
					{tieneDescuento && (
						<span className="estado-badge estado-confirmado">-{torta.descuento}%</span>
					)}
				</span>
				<span style={{ fontFamily: "Fraunces, serif", fontWeight: "700", color: "var(--wine)", fontSize: "1.2rem", textAlign: "right" }}>
					{tieneDescuento && (
						<s style={{ color: "var(--cocoa-soft)", fontSize: "0.85rem", fontWeight: 400, marginRight: "0.4rem" }}>
							${torta.precio.toLocaleString("es-CL")}
						</s>
					)}
					${torta.precioFinal.toLocaleString("es-CL")}
				</span>
			</div>
			<h2 style={{ fontFamily: "Fraunces, serif", color: "var(--wine)", fontSize: "1.25rem", marginBottom: "8px" }}>
				{torta.nombre}
			</h2>
			<p style={{ color: "var(--cocoa-soft)", fontSize: "0.9rem", flexGrow: 1, marginBottom: "16px" }}>
				{torta.descripcion}
			</p>
			<button
				className="btn-agregar"
				onClick={() => esAdmin ? abrirEditor() : agregarAlCarrito()}
			>{botonTexto}</button>
		</article>

		<PopupEditarTorta
			open={editOpen}
			form={form}
			errors={errors}
			isNew={false}
			guardando={guardando}
			setForm={setForm}
			setErrors={setErrors}
			onClose={cerrarEditor}
			onSave={guardarCambios}
			onDelete={() => setEliminarAviso(true)}
			onReset={() => setForm(formularioBase(torta))}
		/>

		<PopupConfirmar
			open={eliminarAviso}
			title="Eliminar producto"
			mensaje={`¿Eliminar '${torta.nombre}' del catálogo?`}
			confirmText="Eliminar"
			onConfirm={eliminarTorta}
			onCancel={() => setEliminarAviso(false)}
			onClose={() => setEliminarAviso(false)}
		/>

		<PopupDialogo
			open={agregado}
			title="Torta agregada"
			onClose={() => setAgregado(false)}
		>
			<p className="dialog-message">{`Se agrego la torta '${torta.nombre}' correctamente.`}</p>
			<div className="dialog-actions">
				<button
					type="button"
					className="btn btn-secondary dialog-button"
					onClick={() => setAgregado(false)}
				>Aceptar</button>
				<button
					type="button"
					className="btn dialog-button dialog-button-danger"
					onClick={() => navigate("/carro")}
				>Ir al carro</button>
			</div>
		</PopupDialogo>
		<PopupDialogo
			open={ocurrio}
			title="Error"
			onClose={() => setOcurrioError(false)}
		>
			<p className="dialog-message">Ocurrio un error al agregar la torta. Intentelo más tarde.</p>
			<div className="dialog-actions">
				<button
					type="button"
					className="btn btn-secondary dialog-button"
					onClick={() => setOcurrioError(false)}
				>Aceptar</button>
			</div>
		</PopupDialogo>
		<PopupDialogo
			open={Boolean(aviso)}
			title="No se pudo completar"
			onClose={() => setAviso("")}
		>
			<p className="dialog-message">{aviso}</p>
			<div className="dialog-actions">
				<button
					type="button"
					className="btn btn-secondary dialog-button"
					onClick={() => setAviso("")}
				>Aceptar</button>
			</div>
		</PopupDialogo>
	</>);
}
