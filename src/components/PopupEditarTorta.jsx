import { useEffect, useRef, useState } from "react";
import CuadroInput from "./CuadroInput";
import PopupDialogo from "./PopupDialogo";
import Torta from "../model/Torta.mjs";

const IMAGEN_VACIA = "https://placehold.co/300x300?text=Dulce+Capricho";

const validacionesForm = {
	nombre: [[(v) => v.trim().length > 0, "El nombre es obligatorio."]],
	precio: [[(v) => Number(v) > 0, "El precio debe ser mayor a 0."]],
	descripcion: [[(v) => v.trim().length > 0, "La descripción es obligatoria."]],
};

/*
	form: { nombre, descripcion, precio, categoria,
	        imagen (link actual, solo para mostrar),
	        imagenArchivo (File elegido o null),
	        quitarImagen (true si se quiere borrar la imagen actual) }
*/
export default function PopupEditarTorta({
	open,
	form,
	errors,
	isNew = false,
	guardando = false,
	setForm,
	setErrors,
	onClose,
	onSave,
	onDelete,
	onReset,
}) {
	const categorias = Torta.Categoria.listaCategorias;
	const inputArchivo = useRef(null);
	const [vistaPrevia, setVistaPrevia] = useState(null);

	// vista previa de la imagen recién elegida (se libera al cambiar o cerrar)
	useEffect(() => {
		if (!form.imagenArchivo) {
			setVistaPrevia(null);
			return;
		}
		const url = URL.createObjectURL(form.imagenArchivo);
		setVistaPrevia(url);
		return () => URL.revokeObjectURL(url);
	}, [form.imagenArchivo]);

	function manejarCambio(campo, valor) {
		setForm((prev) => ({ ...prev, [campo]: valor }));
		setErrors((prev) => ({ ...prev, [campo]: "" }));
	}

	function elegirArchivo(e) {
		const archivo = e.target.files?.[0];
		e.target.value = ""; // permite volver a elegir el mismo archivo
		if (!archivo) return;

		const error = Torta.validarImagen(archivo);
		if (error) {
			setErrors((prev) => ({ ...prev, imagen: error }));
			return;
		}
		setForm((prev) => ({ ...prev, imagenArchivo: archivo, quitarImagen: false }));
		setErrors((prev) => ({ ...prev, imagen: "" }));
	}

	const hayImagenGuardada = Boolean(form.imagen) && !form.quitarImagen;
	const imagenMostrada = vistaPrevia ?? (hayImagenGuardada ? form.imagen : "");

	// el botón secundario cambia según el estado de la imagen
	let accionImagen = null;
	if (form.imagenArchivo)
		accionImagen = {
			texto: "Descartar selección",
			onClick: () => setForm((prev) => ({ ...prev, imagenArchivo: null })),
		};
	else if (hayImagenGuardada)
		accionImagen = {
			texto: "Quitar imagen",
			onClick: () => setForm((prev) => ({ ...prev, quitarImagen: true })),
		};
	else if (form.quitarImagen && form.imagen)
		accionImagen = {
			texto: "Deshacer",
			onClick: () => setForm((prev) => ({ ...prev, quitarImagen: false })),
		};

	return (
		<PopupDialogo
			open={open}
			title={isNew ? "Nueva torta" : "Editar producto"}
			style={{ width: "min(90vw, 46rem)" }}
			onClose={onClose}
		>
			<div style={{ display: "grid", gap: "0.9rem" }}>
				<CuadroInput
					nameId="nombre"
					label="Nombre"
					placeholder="Nombre de la torta"
					value={form.nombre ?? ""}
					onChange={(e) => manejarCambio("nombre", e.target.value)}
					validaciones={validacionesForm.nombre}
					error={errors.nombre ?? ""}
					setError={(mensaje) => setErrors((prev) => ({ ...prev, nombre: mensaje }))}
					onInput={() => setErrors((prev) => ({ ...prev, nombre: "" }))}
				/>

				<div className="form-group" style={{ margin: 0 }}>
					<label htmlFor="categoria">Categoría</label>
					<select
						id="categoria"
						name="categoria"
						value={form.categoria ?? categorias[0]}
						onChange={(e) => manejarCambio("categoria", e.target.value)}
						style={errors.categoria ? { border: "1px solid var(--danger)" } : {}}
					>
						{categorias.map((categoria) => (
							<option key={categoria} value={categoria}>{categoria}</option>
						))}
					</select>
					{errors.categoria && <small style={{ color: "var(--danger)" }}>{errors.categoria}</small>}
				</div>

				<CuadroInput
					nameId="precio"
					label="Precio"
					placeholder="15000"
					value={form.precio ?? 0}
					onChange={(e) => manejarCambio("precio", Number(e.target.value) || 0)}
					validaciones={validacionesForm.precio}
					error={errors.precio ?? ""}
					setError={(mensaje) => setErrors((prev) => ({ ...prev, precio: mensaje }))}
					onInput={() => setErrors((prev) => ({ ...prev, precio: "" }))}
				/>

				<div className="form-group" style={{ margin: 0 }}>
					<label
						htmlFor="imagen-boton"
						style={errors.imagen ? { color: "var(--danger)" } : {}}
					>{errors.imagen ? errors.imagen : "Imagen"}</label>
					<div style={{ display: "flex", gap: "1rem", alignItems: "center", flexWrap: "wrap" }}>
						<div style={{
							width: "96px",
							height: "96px",
							borderRadius: "12px",
							overflow: "hidden",
							flexShrink: 0,
							background: "var(--cream)"
						}}>
							<img
								src={imagenMostrada || IMAGEN_VACIA}
								alt="Vista previa de la imagen"
								style={{ width: "100%", height: "100%", objectFit: "cover" }}
							/>
						</div>
						<div style={{ display: "grid", gap: "0.5rem", justifyItems: "start" }}>
							<input
								ref={inputArchivo}
								type="file"
								accept="image/jpeg,image/png,image/webp,image/gif"
								onChange={elegirArchivo}
								style={{ display: "none" }}
							/>
							<div style={{ display: "flex", gap: "0.5rem", flexWrap: "wrap" }}>
								<button
									id="imagen-boton"
									type="button"
									className="btn btn-secondary dialog-button"
									onClick={() => inputArchivo.current?.click()}
								>
									{imagenMostrada ? "Cambiar imagen" : "Elegir imagen"}
								</button>
								{accionImagen && (
									<button
										type="button"
										className="btn btn-secondary dialog-button"
										onClick={accionImagen.onClick}
									>
										{accionImagen.texto}
									</button>
								)}
							</div>
							<small style={{ color: "var(--cocoa-soft)" }}>
								{form.imagenArchivo
									? `${form.imagenArchivo.name} (se sube al guardar)`
									: form.quitarImagen
										? "La imagen se quitará al guardar."
										: "JPG, PNG, WEBP o GIF, máximo 5 MB."}
							</small>
						</div>
					</div>
				</div>

				<CuadroInput
					nameId="descripcion"
					label="Descripción"
					placeholder="Descripción de la torta"
					value={form.descripcion ?? ""}
					onChange={(e) => manejarCambio("descripcion", e.target.value)}
					validaciones={validacionesForm.descripcion}
					error={errors.descripcion ?? ""}
					setError={(mensaje) => setErrors((prev) => ({ ...prev, descripcion: mensaje }))}
					onInput={() => setErrors((prev) => ({ ...prev, descripcion: "" }))}
				/>
			</div>

			<div className="dialog-actions" style={{ marginTop: "1rem" }}>
				{!isNew && (
					<button
						type="button"
						className="danger-btn dialog-button"
						onClick={onDelete}
						disabled={guardando}
					>
						Eliminar
					</button>
				)}
				<button type="button" className="btn btn-secondary dialog-button" onClick={onReset} disabled={guardando}>
					{isNew ? "Vaciar" : "Restablecer"}
				</button>
				<button type="button" className="btn btn-secondary dialog-button" onClick={onClose} disabled={guardando}>
					Cancelar
				</button>
				<button type="button" className="btn dialog-button" onClick={onSave} disabled={guardando}>
					{guardando ? "Guardando…" : isNew ? "Crear" : "Guardar"}
				</button>
			</div>
		</PopupDialogo>
	);
}
