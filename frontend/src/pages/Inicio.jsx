import { useEffect, useState } from "react";
import Boton from "../components/Botones";

const slides = [
	"/images/panes.jpg",
	"/images/pastelerias-cdmx.jpg",
	"/images/masas.jpg",
];

const portfolioItems = [
	{
		img: "/images/vanguardia.webp",
		category: "Colección Exclusiva",
		title: "Diseño de Vanguardia",
		description: "Nuestra interpretación de la pastelería artística moderna.",
		className: "grid-col-2 grid-row-2",
	},
	{
		img: "/images/boda.webp",
		category: "Bodas",
		title: "Elegancia Minimalista",
		description: "Elegancia pura en cada capa.",
		className: "grid-col-2",
	},
	{
		img: "/images/cumpleanos.webp",
		category: "Celebraciones",
		title: "Colores de Fiesta",
		description: "Alegría comestible para todas las edades.",
		className: "grid-row-2",
	},
	{
		img: "/images/detalle.jpg",
		title: "Texturas & Sabores",
		className: "",
	},
	{
		img: "/images/minipastel.jpg",
		category: "Mini Dulces",
		title: "El Capricho Perfecto",
		className: "grid-col-2",
	},
	{
		img: "/images/evento.jpg",
		title: "Eventos Únicos",
		className: "",
	},
];

export default function Inicio() {
	const [slideIndex, setSlideIndex] = useState(0);

	useEffect(() => {
		const timer = setInterval(() => {
			setSlideIndex((prev) => (prev + 1) % slides.length);
		}, 5000);
		return () => clearInterval(timer);
	}, []);

	const mostrarAnterior = () => {
		setSlideIndex((prev) => (prev - 1 + slides.length) % slides.length);
	};

	const mostrarSiguiente = () => {
		setSlideIndex((prev) => (prev + 1) % slides.length);
	};

	return (
		<>
			<section className="hero">
				<div className="hero-carrusel" aria-label="Galería de tortas">
					{slides.map((src, index) => (
						<div
							key={src}
							className={`hero-slide ${index === slideIndex ? "activo" : ""}`}
						>
							<img src={src} alt="" />
						</div>
					))}
				</div>

				<div className="hero-inner">
					<span className="eyebrow">Reposteria artesanal</span>
					<h1>Repostería Artesanal hecha con Amor</h1>
					<p>Endulza tus momentos especiales con nuestros productos 100% frescos.</p>
					<Boton type="button" onClick={() => window.location.href = "/tortas"}>Ver Catálogo</Boton>
				</div>

				<button
					type="button"
					className="hero-btn hero-btn-prev"
					id="hero-btn-prev"
					onClick={mostrarAnterior}
					aria-label="Anterior"
				>
					&#10094;
				</button>
				<button
					type="button"
					className="hero-btn hero-btn-next"
					id="hero-btn-next"
					onClick={mostrarSiguiente}
					aria-label="Siguiente"
				>
					&#10095;
				</button>
				<div className="hero-dots" aria-label="Indicadores del carrusel">
					{slides.map((_, index) => (
						<button
							key={index}
							type="button"
							className={index === slideIndex ? "dot activo" : "dot"}
							onClick={() => setSlideIndex(index)}
							aria-label={`Ir a la diapositiva ${index + 1}`}
						/>
					))}
				</div>
			</section>

			<section id="portafolio-pasteles" className="portafolio-grid">
				{portfolioItems.map((item, index) => (
					<div key={`${item.title}-${index}`} className={`portafolio-item ${item.className}`.trim()}>
						<img src={item.img} alt={item.title || "Pastel Dulce Capricho"} className={item.img.includes("boda") || item.img.includes("detalle") ? "ajuste-arriba" : ""} />
						<div className="portafolio-text overlay-bottom">
							{item.category && <span className="project-category">{item.category}</span>}
							<h3 className="project-title">{item.title}</h3>
							{item.description && <p className="project-description">{item.description}</p>}
						</div>
					</div>
				))}
			</section>
		</>
	);
}
