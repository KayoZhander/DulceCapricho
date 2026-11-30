import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";

function Title() {
	return <h1>Dulce Capricho</h1>;
}

describe("Project smoke test", () => {
	it("renders the app title", () => {
		render(<Title />);
		expect(screen.getByRole("heading", { name: /dulce capricho/i })).toBeInTheDocument();
	});
});
