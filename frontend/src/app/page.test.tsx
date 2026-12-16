import "@testing-library/jest-dom/vitest";
import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import Home from "./page";

describe("Home", () => {
  it("renderiza o título principal do CineReserve", () => {
    render(<Home />);

    expect(
      screen.getByRole("heading", { name: /cinereserve/i }),
    ).toBeInTheDocument();
  });
});
