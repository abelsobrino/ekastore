-- Migración aditiva; ejecutar en Supabase SQL Editor antes del backend.
-- Prefijo eka_ para no interferir con tablas de propuestas previas.
BEGIN;
CREATE TABLE IF NOT EXISTS public.eka_proveedor (
 id varchar(36) PRIMARY KEY, nombre varchar(100) NOT NULL, telefono varchar(30), email varchar(100)
);
CREATE TABLE IF NOT EXISTS public.eka_reabastecimiento (
 id varchar(36) PRIMARY KEY, proveedor_id varchar(36) NOT NULL REFERENCES public.eka_proveedor(id),
 codigo_producto varchar(10) NOT NULL REFERENCES public.producto(codigo), fecha date NOT NULL,
 cantidad integer NOT NULL CHECK(cantidad > 0), costo_unitario numeric(10,2) NOT NULL CHECK(costo_unitario > 0)
);
CREATE TABLE IF NOT EXISTS public.eka_movimiento_cuenta (
 id varchar(36) PRIMARY KEY, fecha date NOT NULL, tipo varchar(10) NOT NULL CHECK(tipo IN ('INGRESO','EGRESO')),
 concepto varchar(200) NOT NULL, monto numeric(10,2) NOT NULL CHECK(monto > 0)
);
CREATE TABLE IF NOT EXISTS public.eka_promocion (
 id varchar(36) PRIMARY KEY, codigo_producto varchar(10) NOT NULL REFERENCES public.producto(codigo),
 nombre varchar(100) NOT NULL, descuento numeric(5,2) NOT NULL CHECK(descuento > 0 AND descuento <= 100),
 inicio date NOT NULL, fin date NOT NULL CHECK(fin >= inicio), activa boolean NOT NULL
);
ALTER TABLE public.eka_proveedor ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.eka_reabastecimiento ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.eka_movimiento_cuenta ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.eka_promocion ENABLE ROW LEVEL SECURITY;
COMMIT;
