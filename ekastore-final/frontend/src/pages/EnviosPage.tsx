import { useCallback, useEffect, useState } from "react";
import { peticionApi } from "../services/authApi";

type Envio = {
  nroEnvio: string;
  nroPedido: string;
  fecha: string;
  agencia: string;
  codigoSeguimiento: string | null;
  estado: string;
};

export default function EnviosPage() {
  const [envios, setEnvios] = useState<Envio[]>([]);
  const [nroPedido, setNroPedido] = useState("");
  const [agencia, setAgencia] = useState("SHALOM");
  const [codigoSeguimiento, setCodigoSeguimiento] = useState("");
  const [codigos, setCodigos] = useState<Record<string, string>>({});
  const [cargando, setCargando] = useState(true);
  const [procesando, setProcesando] = useState(false);
  const [error, setError] = useState("");
  const [mensaje, setMensaje] = useState("");

  const cargarEnvios = useCallback(async () => {
    try {
      const datos = await peticionApi<Envio[]>("/api/envios");
      setEnvios(datos);
      setCodigos(
        Object.fromEntries(
          datos.map((e) => [e.nroEnvio, e.codigoSeguimiento ?? ""]),
        ),
      );
      setError("");
    } catch (e) {
      setError(e instanceof Error ? e.message : "Error al cargar envíos");
    } finally {
      setCargando(false);
    }
  }, []);

  useEffect(() => {
    void cargarEnvios();
  }, [cargarEnvios]);

  async function registrar(evento: React.FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    setProcesando(true);
    setError("");
    setMensaje("");

    try {
      await peticionApi<Envio>("/api/envios", "POST", {
        nroPedido: nroPedido.trim(),
        agencia: agencia.trim() || "SHALOM",
        codigoSeguimiento: codigoSeguimiento.trim() || null,
      });

      setMensaje("Envío registrado correctamente.");
      setNroPedido("");
      setCodigoSeguimiento("");
      await cargarEnvios();
    } catch (e) {
      setError(e instanceof Error ? e.message : "No se pudo registrar");
    } finally {
      setProcesando(false);
    }
  }

  async function actualizarSeguimiento(envio: Envio) {
    const codigo = (codigos[envio.nroEnvio] ?? "").trim();

    if (!codigo) {
      setError("Debes ingresar un código de seguimiento.");
      return;
    }

    setProcesando(true);
    setError("");
    setMensaje("");

    try {
      await peticionApi<Envio>(
        `/api/envios/${encodeURIComponent(envio.nroEnvio)}/seguimiento`,
        "PUT",
        { codigoSeguimiento: codigo },
      );

      setMensaje("Código de seguimiento actualizado.");
      await cargarEnvios();
    } catch (e) {
      setError(e instanceof Error ? e.message : "Error al actualizar");
    } finally {
      setProcesando(false);
    }
  }

  async function confirmarRecepcion(envio: Envio) {
    if (!window.confirm("¿Confirmar que el cliente recibió el pedido?")) {
      return;
    }

    setProcesando(true);
    setError("");
    setMensaje("");

    try {
      await peticionApi<Envio>(
        `/api/envios/${encodeURIComponent(envio.nroEnvio)}/confirmar-recepcion`,
        "POST",
      );

      setMensaje("Recepción confirmada correctamente.");
      await cargarEnvios();
    } catch (e) {
      setError(e instanceof Error ? e.message : "Error al confirmar");
    } finally {
      setProcesando(false);
    }
  }

  return (
    <div>
      <header className="encabezado">
        <h1>Envíos nacionales</h1>
        <p>Registro y seguimiento de pedidos enviados por agencia.</p>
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
        <h2>Registrar nuevo envío</h2>

        <form className="formulario" onSubmit={registrar}>
          <label>
            Número de pedido
            <input
              value={nroPedido}
              onChange={(e) => setNroPedido(e.target.value)}
              placeholder="Ejemplo: P000000001"
              maxLength={10}
              required
            />
          </label>

          <label>
            Agencia de envío
            <input
              value={agencia}
              onChange={(e) => setAgencia(e.target.value)}
              maxLength={50}
              required
            />
          </label>

          <label>
            Código de seguimiento (opcional)
            <input
              value={codigoSeguimiento}
              onChange={(e) => setCodigoSeguimiento(e.target.value)}
              maxLength={50}
              placeholder="Se puede agregar después"
            />
          </label>

          <button className="boton" type="submit" disabled={procesando}>
            {procesando ? "Procesando..." : "Registrar envío"}
          </button>
        </form>
      </section>

      <section className="panel">
        <h2>Envíos registrados</h2>

        {cargando ? (
          <p>Cargando envíos...</p>
        ) : (
          <div className="tabla-contenedor">
            <table>
              <thead>
                <tr>
                  <th>Envío</th>
                  <th>Pedido</th>
                  <th>Agencia</th>
                  <th>Fecha</th>
                  <th>Estado</th>
                  <th>Seguimiento</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                {envios.length === 0 && (
                  <tr>
                    <td colSpan={7}>No hay envíos registrados.</td>
                  </tr>
                )}

                {envios.map((envio) => (
                  <tr key={envio.nroEnvio}>
                    <td>{envio.nroEnvio}</td>
                    <td>{envio.nroPedido}</td>
                    <td>{envio.agencia}</td>
                    <td>{envio.fecha}</td>
                    <td>{envio.estado}</td>
                    <td>
                      <input
                        aria-label={`Seguimiento de ${envio.nroEnvio}`}
                        value={codigos[envio.nroEnvio] ?? ""}
                        onChange={(e) =>
                          setCodigos((anterior) => ({
                            ...anterior,
                            [envio.nroEnvio]: e.target.value,
                          }))
                        }
                        maxLength={50}
                        disabled={envio.estado === "ENTREGADO"}
                      />
                    </td>
                    <td>
                      {envio.estado !== "ENTREGADO" && (
                        <>
                          <button
                            type="button"
                            disabled={procesando}
                            onClick={() => actualizarSeguimiento(envio)}
                          >
                            Guardar código
                          </button>

                          <button
                            type="button"
                            disabled={procesando}
                            onClick={() => confirmarRecepcion(envio)}
                          >
                            Confirmar recepción
                          </button>
                        </>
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
