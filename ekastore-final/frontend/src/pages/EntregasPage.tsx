import { useCallback, useEffect, useState } from "react";
import type { FormEvent } from "react";
import { peticionApi } from "../services/authApi";

type Entrega = {
  nroEntrega: string;
  nroPedido: string;
  fecha: string;
  lugar: string;
  estado: string;
};

export default function EntregasPage() {
  const [entregas, setEntregas] = useState<Entrega[]>([]);
  const [nroPedido, setNroPedido] = useState("");
  const [fecha, setFecha] = useState("");
  const [lugar, setLugar] = useState("");
  const [cargando, setCargando] = useState(true);
  const [procesando, setProcesando] = useState(false);
  const [error, setError] = useState("");
  const [mensaje, setMensaje] = useState("");

  const cargarEntregas = useCallback(async () => {
    try {
      const datos = await peticionApi<Entrega[]>("/api/entregas");
      setEntregas(datos);
      setError("");
    } catch (e) {
      setError(e instanceof Error ? e.message : "Error al cargar entregas");
    } finally {
      setCargando(false);
    }
  }, []);

  useEffect(() => {
    void cargarEntregas();
  }, [cargarEntregas]);

  async function programar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    setProcesando(true);
    setError("");
    setMensaje("");

    try {
      await peticionApi<Entrega>("/api/entregas", "POST", {
        nroPedido: nroPedido.trim(),
        fecha: fecha || null,
        lugar: lugar.trim(),
      });

      setMensaje("Entrega programada correctamente.");
      setNroPedido("");
      setFecha("");
      setLugar("");

      await cargarEntregas();
    } catch (e) {
      setError(e instanceof Error ? e.message : "No se pudo programar");
    } finally {
      setProcesando(false);
    }
  }

  async function confirmar(entrega: Entrega) {
    const aceptar = window.confirm(
      `¿Confirmar que el pedido ${entrega.nroPedido} fue entregado?`,
    );

    if (!aceptar) return;

    setProcesando(true);
    setError("");
    setMensaje("");

    try {
      await peticionApi<Entrega>(
        `/api/entregas/${encodeURIComponent(entrega.nroEntrega)}/confirmar`,
        "POST",
      );

      setMensaje("Entrega confirmada correctamente.");
      await cargarEntregas();
    } catch (e) {
      setError(e instanceof Error ? e.message : "No se pudo confirmar");
    } finally {
      setProcesando(false);
    }
  }

  return (
    <div>
      <header className="encabezado">
        <h1>Entregas locales</h1>
        <p>Programa y confirma entregas de pedidos a clientes.</p>
      </header>

      {error && (
        <p role="alert" style={{ color: "#b42318" }}>
          {error}
        </p>
      )}

      {mensaje && (
        <p role="status" style={{ color: "#16803d" }}>
          {mensaje}
        </p>
      )}

      <section className="panel">
        <h2>Programar entrega</h2>

        <form className="formulario" onSubmit={programar}>
          <label>
            Número de pedido
            <input
              value={nroPedido}
              onChange={(e) => setNroPedido(e.target.value)}
              maxLength={10}
              placeholder="Número del pedido"
              required
            />
          </label>

          <label>
            Fecha de entrega
            <input
              type="date"
              value={fecha}
              min={new Date().toLocaleDateString("en-CA")}
              onChange={(e) => setFecha(e.target.value)}
            />
          </label>

          <label>
            Lugar de entrega
            <input
              value={lugar}
              onChange={(e) => setLugar(e.target.value)}
              maxLength={100}
              placeholder="Ejemplo: Recojo en tienda"
              required
            />
          </label>

          <button type="submit" disabled={procesando}>
            {procesando ? "Procesando..." : "Programar entrega"}
          </button>
        </form>
      </section>

      <section className="panel">
        <h2>Entregas registradas</h2>

        {cargando ? (
          <p>Cargando entregas...</p>
        ) : (
          <div className="tabla-contenedor">
            <table>
              <thead>
                <tr>
                  <th>Entrega</th>
                  <th>Pedido</th>
                  <th>Fecha</th>
                  <th>Lugar</th>
                  <th>Estado</th>
                  <th>Acciones</th>
                </tr>
              </thead>

              <tbody>
                {entregas.length === 0 && (
                  <tr>
                    <td colSpan={6}>No hay entregas registradas.</td>
                  </tr>
                )}

                {entregas.map((entrega) => (
                  <tr key={entrega.nroEntrega}>
                    <td>{entrega.nroEntrega}</td>
                    <td>{entrega.nroPedido}</td>
                    <td>{entrega.fecha}</td>
                    <td>{entrega.lugar}</td>
                    <td>{entrega.estado}</td>
                    <td>
                      {entrega.estado === "PROGRAMADA" && (
                        <button
                          type="button"
                          disabled={procesando}
                          onClick={() => confirmar(entrega)}
                        >
                          Confirmar entrega
                        </button>
                      )}

                      {entrega.estado === "CONFIRMADA" && (
                        <span>Entregado</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
