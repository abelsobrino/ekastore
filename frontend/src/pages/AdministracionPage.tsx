import { useCallback, useEffect, useState } from "react";
import type { FormEvent, InputHTMLAttributes, ReactNode } from "react";
import { peticionApi } from "../services/authApi";
import { listarProductos } from "../services/productosApi";
import type { Producto } from "../types/Producto";

export type Modulo = "proveedores" | "reabastecimientos" | "cuentas" | "promociones" | "reportes";
type Proveedor = {id:string; nombre:string; telefono:string; email:string};
type Reposicion = {id:string; proveedorId:string; codigoProducto:string; fecha:string; cantidad:number; costoUnitario:number};
type Cuenta = {id:string; fecha:string; tipo:string; concepto:string; monto:number; origen:string};
type Promo = {id:string; codigoProducto:string; nombre:string; descuento:number; inicio:string; fin:string; activa:boolean};
type Existencia = {codigoProducto:string; nombre:string; marca:string; cantidad:number; stockMinimo:number};
type Reporte = {pedidos:number; entregados:number; ventas:number; ingresos:number; egresos:number; saldo:number; existencias:Existencia[]; movimientos:Cuenta[]};
const hoy = () => new Intl.DateTimeFormat("sv-SE",{timeZone:"America/Lima",year:"numeric",month:"2-digit",day:"2-digit"}).format(new Date());
const moneda = (n:number) => new Intl.NumberFormat("es-PE",{style:"currency",currency:"PEN"}).format(n);
const titulos:Record<Modulo,string> = {proveedores:"Gestión de proveedores",reabastecimientos:"Reabastecimiento",cuentas:"Ingresos y egresos",promociones:"Promociones",reportes:"Reportes administrativos"};
const inicial = () => ({nombre:"",telefono:"",email:"",proveedorId:"",codigoProducto:"",cantidad:"1",costoUnitario:"",fecha:hoy(),tipo:"EGRESO",concepto:"",monto:"",descuento:"",inicio:hoy(),fin:hoy(),activa:true});
export default function AdministracionPage({modulo}:{modulo:Modulo}) {
  const [proveedores,setProveedores]=useState<Proveedor[]>([]);
  const [productos,setProductos]=useState<Producto[]>([]);
  const [reposiciones,setReposiciones]=useState<Reposicion[]>([]);
  const [cuentas,setCuentas]=useState<Cuenta[]>([]);
  const [promos,setPromos]=useState<Promo[]>([]);
  const [reporte,setReporte]=useState<Reporte|null>(null);
  const [form,setForm]=useState(inicial);
  const [editando,setEditando]=useState("");
  const [busqueda,setBusqueda]=useState("");
  const [desde,setDesde]=useState(hoy().slice(0,7)+"-01");
  const [hasta,setHasta]=useState(hoy());
  const [ocupado,setOcupado]=useState(true);
  const [error,setError]=useState("");
  const [mensaje,setMensaje]=useState("");
  const cambiar=(k:keyof ReturnType<typeof inicial>,v:string|boolean)=>setForm(f=>({...f,[k]:v}));
  const coincide=(...v:unknown[])=>v.join(" ").toLowerCase().includes(busqueda.trim().toLowerCase());
  const nombreProducto=(codigo:string)=>productos.find(p=>p.codigo===codigo)?.nombre||codigo;
  const cargar = useCallback(async (inicio = hoy().slice(0,7)+"-01", fin = hoy()) => {
    if(modulo==="proveedores"||modulo==="reabastecimientos") setProveedores(await peticionApi<Proveedor[]>("/api/proveedores"));
    if(modulo==="promociones"||modulo==="reabastecimientos") setProductos(await listarProductos());
    if(modulo==="reabastecimientos") setReposiciones(await peticionApi<Reposicion[]>("/api/reabastecimientos"));
    if(modulo==="cuentas") setCuentas(await peticionApi<Cuenta[]>("/api/cuentas"));
    if(modulo==="promociones") setPromos(await peticionApi<Promo[]>("/api/promociones"));
    if(modulo==="reportes") setReporte(await peticionApi<Reporte>("/api/reportes?"+new URLSearchParams({desde:inicio,hasta:fin})));
  }, [modulo]);
  useEffect(()=>{cargar().catch(e=>setError(String(e.message||e))).finally(()=>setOcupado(false));},[cargar]);
  async function guardar(e:FormEvent){
    e.preventDefault(); setOcupado(true);setError("");setMensaje("");
    try{
      const datos=modulo==="proveedores"?{nombre:form.nombre,telefono:form.telefono,email:form.email}:
        modulo==="reabastecimientos"?{proveedorId:form.proveedorId,codigoProducto:form.codigoProducto,cantidad:Number(form.cantidad),costoUnitario:Number(form.costoUnitario)}:
        modulo==="cuentas"?{fecha:form.fecha,tipo:form.tipo,concepto:form.concepto,monto:Number(form.monto)}:
        {codigoProducto:form.codigoProducto,nombre:form.nombre,descuento:Number(form.descuento),inicio:form.inicio,fin:form.fin,activa:form.activa};
      await peticionApi("/api/"+modulo+(editando?"/"+encodeURIComponent(editando):""),editando?"PUT":"POST",datos);
      setForm(inicial());setEditando("");setMensaje("Registro guardado correctamente.");await cargar();
    }catch(e){setError(e instanceof Error?e.message:"No se pudo guardar.");}finally{setOcupado(false);}
  }
  const campo=(k:keyof ReturnType<typeof inicial>,label:string,tipo="text",extra:InputHTMLAttributes<HTMLInputElement>={})=><label className="campo">{label}<input type={tipo} value={String(form[k])} onChange={e=>cambiar(k,e.target.value)} {...extra}/></label>;
  const selectProducto=<label className="campo">Producto<select required value={form.codigoProducto} onChange={e=>cambiar("codigoProducto",e.target.value)}><option value="">Seleccionar producto</option>{productos.map(p=><option key={p.codigo} value={p.codigo}>{p.codigo} · {p.nombre}</option>)}</select></label>;
  const tabla=(cab:string[],filas:ReactNode[][])=><div className="tabla-scroll"><table><thead><tr>{cab.map(c=><th key={c}>{c}</th>)}</tr></thead><tbody>{filas.map((f,i)=><tr key={i}>{f.map((v,k)=><td key={k}>{v}</td>)}</tr>)}</tbody></table>{!filas.length&&<p>No hay registros que mostrar.</p>}</div>;
  const tablaCuentas=(lista:Cuenta[])=>tabla(["Fecha","Tipo","Concepto","Origen","Monto"],lista.map(c=>[c.fecha,c.tipo,c.concepto,c.origen,<span key={c.id} className={c.tipo==="EGRESO"?"monto-egreso":"monto-ingreso"}>{moneda(c.tipo==="EGRESO"?-Number(c.monto):Number(c.monto))}</span>]));
  const resumen=(lista:Cuenta[])=>{
    const ingresos=lista.filter(c=>c.tipo==="INGRESO").reduce((a,c)=>a+Number(c.monto),0);
    const egresos=lista.filter(c=>c.tipo==="EGRESO").reduce((a,c)=>a+Number(c.monto),0);
    return <div className="admin-resumen">{[["Ingresos",ingresos],["Egresos",egresos],["Saldo",ingresos-egresos]].map(([t,v])=><div className="panel" key={t}><p>{t}</p><strong>{moneda(Number(v))}</strong></div>)}</div>;
  };
  return <>
    <header className="encabezado"><div><span className="etiqueta">SISTEMA DE GESTIÓN</span><h1>{titulos[modulo]}</h1><p>Administración comercial de Eka Store.</p></div></header>
    {error&&<p role="alert" className="error">{error}</p>}{mensaje&&<p role="status" className="mensaje">{mensaje}</p>}
    {modulo!=="reportes"&&<section className="panel"><h2>{editando?"Modificar registro":"Registrar nuevo"}</h2>
      <form onSubmit={guardar} className="admin-form">
        {modulo==="proveedores"&&<>{campo("nombre","Nombre","text",{required:true,maxLength:100})}{campo("telefono","Teléfono","tel",{maxLength:30})}{campo("email","Correo electrónico","email",{maxLength:100})}</>}
        {modulo==="reabastecimientos"&&<><label className="campo">Proveedor<select required value={form.proveedorId} onChange={e=>cambiar("proveedorId",e.target.value)}><option value="">Seleccionar proveedor</option>{proveedores.map(p=><option key={p.id} value={p.id}>{p.nombre}</option>)}</select></label>{selectProducto}{campo("cantidad","Cantidad","number",{required:true,min:1,max:1000000,step:1})}{campo("costoUnitario","Costo unitario (S/)","number",{required:true,min:.01,max:99999999.99,step:.01})}<p>Total: {moneda(Number(form.cantidad)*Number(form.costoUnitario))}. Se registra una entrada de inventario y un egreso.</p></>}
        {modulo==="cuentas"&&<>{campo("fecha","Fecha","date",{required:true,max:hoy()})}<label className="campo">Tipo<select value={form.tipo} onChange={e=>cambiar("tipo",e.target.value)}><option>INGRESO</option><option>EGRESO</option></select></label>{campo("concepto","Concepto","text",{required:true,maxLength:200})}{campo("monto","Monto (S/)","number",{required:true,min:.01,max:99999999.99,step:.01})}<p>Los pagos y compras ya se reflejan automáticamente; registra aquí solo otros movimientos.</p></>}
        {modulo==="promociones"&&<>{selectProducto}{campo("nombre","Nombre de promoción","text",{required:true,maxLength:100})}{campo("descuento","Descuento (%)","number",{required:true,min:.01,max:100,step:.01})}{campo("inicio","Inicio","date",{required:true})}{campo("fin","Fin","date",{required:true,min:form.inicio})}<label className="admin-check"><input type="checkbox" checked={form.activa} onChange={e=>cambiar("activa",e.target.checked)}/> Habilitada</label><p>Registro informativo de promociones; no modifica automáticamente los precios de pedidos.</p></>}
        <div className="admin-actions"><button className="boton principal" disabled={ocupado}>{ocupado?"Procesando...":"Guardar"}</button>{editando&&<button type="button" className="boton" onClick={()=>{setEditando("");setForm(inicial());}}>Cancelar</button>}</div>
      </form>
    </section>}
    {modulo==="cuentas"&&resumen(cuentas)}
    {modulo!=="reportes"&&<section className="panel"><h2>Registros</h2><label className="campo">Buscar<input value={busqueda} onChange={e=>setBusqueda(e.target.value)} placeholder="Buscar registro..."/></label>
      {modulo==="proveedores"&&tabla(["Nombre","Teléfono","Correo","Acción"],proveedores.filter(p=>coincide(p.nombre,p.telefono,p.email)).map(p=>[p.nombre,p.telefono||"—",p.email||"—",<button key={p.id} className="boton" onClick={()=>{setEditando(p.id);setForm({...inicial(),nombre:p.nombre,telefono:p.telefono||"",email:p.email||""});}}>Editar</button>]))}
      {modulo==="reabastecimientos"&&tabla(["Fecha","Proveedor","Producto","Cantidad","Costo unit.","Total"],reposiciones.filter(r=>coincide(r.fecha,nombreProducto(r.codigoProducto),proveedores.find(p=>p.id===r.proveedorId)?.nombre)).map(r=>[r.fecha,proveedores.find(p=>p.id===r.proveedorId)?.nombre||r.proveedorId,nombreProducto(r.codigoProducto),r.cantidad,moneda(r.costoUnitario),moneda(r.cantidad*r.costoUnitario)]))}
      {modulo==="cuentas"&&tablaCuentas(cuentas.filter(c=>coincide(c.fecha,c.tipo,c.concepto,c.origen)))}
      {modulo==="promociones"&&tabla(["Producto","Promoción","Descuento","Vigencia","Estado","Acción"],promos.filter(p=>coincide(p.nombre,nombreProducto(p.codigoProducto))).map(p=>[nombreProducto(p.codigoProducto),p.nombre,p.descuento+"%",p.inicio+" – "+p.fin,!p.activa?"Deshabilitada":hoy()<p.inicio?"Programada":hoy()>p.fin?"Vencida":"Vigente",<button key={p.id} className="boton" onClick={()=>{setEditando(p.id);setForm({...inicial(),codigoProducto:p.codigoProducto,nombre:p.nombre,descuento:String(p.descuento),inicio:p.inicio,fin:p.fin,activa:p.activa});}}>Editar</button>]))}
    </section>}
    {modulo==="reportes"&&<><section className="panel"><h2>Periodo de consulta</h2><form className="admin-form" onSubmit={async e=>{e.preventDefault();setOcupado(true);setError("");try{await cargar(desde,hasta);}catch(e){setError(e instanceof Error?e.message:"Error de consulta");}finally{setOcupado(false);}}}><label className="campo">Desde<input type="date" required value={desde} onChange={e=>setDesde(e.target.value)}/></label><label className="campo">Hasta<input type="date" required min={desde} value={hasta} onChange={e=>setHasta(e.target.value)}/></label><button className="boton principal" disabled={ocupado}>Consultar</button></form></section>
      {reporte&&<><div className="admin-resumen">{[["Pedidos",reporte.pedidos],["Entregados",reporte.entregados],["Valor de pedidos",moneda(reporte.ventas)]].map(([t,v])=><div className="panel" key={t}><p>{t}</p><strong>{v}</strong></div>)}</div>{resumen(reporte.movimientos)}<section className="panel"><h2>Existencias actuales (no históricas)</h2>{tabla(["Código","Producto","Marca","Stock","Stock mínimo"],reporte.existencias.map(i=>[i.codigoProducto,i.nombre,i.marca,i.cantidad,i.stockMinimo]))}</section><section className="panel"><h2>Movimientos del periodo</h2>{tablaCuentas(reporte.movimientos)}</section></>}
    </>}
  </>;
}
