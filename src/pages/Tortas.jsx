import React, { useCallback, useContext, useEffect, useState } from "react";
import Torta from "../model/Torta.mjs";
import TortaItem from "../components/TortaItem";
import Titulo from "../components/Titulo";
import PopupEditarTorta from "../components/PopupEditarTorta";
import PopupDialogo from "../components/PopupDialogo";
import { UsuarioContext } from "../contexts/AuthContext";
import Usuario from "../model/Usuario.mjs";
import "../styles/tortas.css";

function formularioBase() {
	return {
		nombre: "",
		descripcion: "",
		precio: 0,
		imagen: "",
		imagenArchivo: null,
		quitarImagen: false,
		categoria: Torta.Categoria.Frutales,
	};
}

export default function Tortas() {
	const { usuario } = useContext(UsuarioContext);
	const [tortas, setTortas] = useState([]);
	const [cargando, setCargando] = useState(true);
	const [errorCarga, setErrorCarga] = useState("");
	const [categoria, setCategoria] = useState("Todas");
	const [editorOpen, setEditorOpen] = useState(false);
	const [form, setForm] = useState(formularioBase());
	const [errors, setErrors] = useState({});
	const [guardando, setGuardando] = useState(false);
	const [aviso, setAviso] = useState("");

	// pide el catalogo al backend; lo usan la carga inicial y los items después de editar/eliminar
	const recargar = useCallback(async () => {
		try {
			const lista = await Torta.cargarCatalogo();
			setTortas([...lista]);
			setErrorCarga("");
		} catch (e) {
			setErrorCarga(e.message);
		} finally {
			setCargando(false);
		}
	}, []);

	useEffect(() => {
		recargar();
	}, [recargar]);

	const tortasFiltradas = categoria === "Todas"
		? tortas
		: tortas.filter(t => t.categoria === categoria);

	const esAdmin = usuario && usuario.rol === Usuario.Rol.Admin;

	function abrirCrearTorta() {
		setForm(formularioBase());
		setErrors({});
		setEditorOpen(true);
	}

	function cerrarEditor() {
		setEditorOpen(false);
		setErrors({});
		setForm(formularioBase());
	}

	async function guardarCambios() {
		const erroresNuevos = Torta.validarFormulario(form);
		setErrors(erroresNuevos);
		if (Object.keys(erroresNuevos).length > 0)
			return;

		setGuardando(true);
		try {
			const { errorImagen } = await Torta.guardarDesdeFormulario(null, form);
			cerrarEditor();
			await recargar();
			if (errorImagen)
				setAviso(`La torta se creó, pero la imagen no se pudo subir: ${errorImagen}`);
		} catch (e) {
			setAviso(e.message);
		} finally {
			setGuardando(false);
		}
	}

	return (
		<div className="page-padding" style={{ paddingBottom: "2rem" }}>
			<Titulo titulo="Nuestras Tortas" subtitulo="Catálogo exclusivo de repostería artesanal Dulce Capricho" />

			<div className="pedidos-toolbar">
				<div className="toolbar-group">
					<label>Categoría:</label>
					{["Todas", ...Torta.Categoria.listaCategorias].map(cat => (
						<button
							key={cat}
							className={categoria === cat ? "btn" : "light-btn"}
							style={{
								fontSize: "0.9rem",
								fontWeight: 600,
								padding: "8px 16px",
								borderRadius: "20px",
								cursor: "pointer"
							}}
							onClick={() => setCategoria(cat)}
						>{cat}</button>
					))}
				</div>

				{esAdmin && (
					<button
						type="button"
						className="btn"
						style={{
							marginTop: "0.6rem",
							fontSize: "0.9rem",
							fontWeight: 600,
							padding: "8px 16px",
							borderRadius: "20px",
							cursor: "pointer"
						}}
						onClick={abrirCrearTorta}
					>
						Añadir torta
					</button>
				)}
			</div>

			{cargando && (
				<p style={{ color: "var(--cocoa-soft)" }}>Cargando catálogo…</p>
			)}

			{!cargando && errorCarga && (
				<div style={{ display: "grid", gap: "12px", justifyItems: "start" }}>
					<p style={{ color: "var(--danger)" }}>No se pudo cargar el catálogo: {errorCarga}</p>
					<button
						type="button"
						className="btn"
						style={{ padding: "8px 16px", borderRadius: "20px", cursor: "pointer" }}
						onClick={() => { setCargando(true); recargar(); }}
					>
						Reintentar
					</button>
				</div>
			)}

			{!cargando && !errorCarga && tortasFiltradas.length === 0 && (
				<p style={{ color: "var(--cocoa-soft)" }}>No hay tortas en esta categoría.</p>
			)}

			<section style={{
				display: "grid",
				gridTemplateColumns: "repeat(auto-fill, minmax(280px, 1fr))",
				gap: "24px"
			}}>
				{tortasFiltradas.map(torta => <TortaItem torta={torta} key={torta.id} onCambio={recargar} />)}
			</section>

			<PopupEditarTorta
				open={editorOpen}
				form={form}
				errors={errors}
				isNew={true}
				guardando={guardando}
				setForm={setForm}
				setErrors={setErrors}
				onClose={cerrarEditor}
				onSave={guardarCambios}
				onDelete={() => { }}
				onReset={() => setForm(formularioBase())}
			/>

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
		</div>
	);
}
