-- Ejecutar después de 002_v1.0.2.sql.
-- No inventar horas para movimientos históricos.
BEGIN;
ALTER TABLE public.pago ADD COLUMN IF NOT EXISTS registrado_en timestamptz;
ALTER TABLE public.eka_movimiento_cuenta ADD COLUMN IF NOT EXISTS registrado_en timestamptz;
ALTER TABLE public.eka_reabastecimiento ADD COLUMN IF NOT EXISTS registrado_en timestamptz;
ALTER TABLE public.pago ALTER COLUMN registrado_en SET DEFAULT clock_timestamp();
ALTER TABLE public.eka_movimiento_cuenta ALTER COLUMN registrado_en SET DEFAULT clock_timestamp();
ALTER TABLE public.eka_reabastecimiento ALTER COLUMN registrado_en SET DEFAULT clock_timestamp();
COMMIT;
