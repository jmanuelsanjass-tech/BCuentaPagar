CREATE TABLE IF NOT EXISTS public.corte_semanal (
    corte_semanal_id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sucursal_id         INTEGER NOT NULL,
    caja_id             INTEGER NOT NULL DEFAULT 0,
    fecha_inicio        DATE NOT NULL,
    fecha_fin           DATE NOT NULL,
    total_ventas        NUMERIC(14,2) NOT NULL DEFAULT 0,
    total_diferencia    NUMERIC(12,2) NOT NULL DEFAULT 0,
    total_gastos        NUMERIC(12,2) NOT NULL DEFAULT 0,
    efectivo_retirado   NUMERIC(12,2) NOT NULL DEFAULT 0,
    efectivo_depositado NUMERIC(12,2) NOT NULL DEFAULT 0,
    efectivo_transito   NUMERIC(12,2) NOT NULL DEFAULT 0,
    dias_con_diferencia INTEGER NOT NULL DEFAULT 0,
    hash_integridad     VARCHAR(64) NOT NULL,
    fecha_registro      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK (fecha_fin >= fecha_inicio),
    UNIQUE (sucursal_id, caja_id, fecha_inicio, fecha_fin)
);

CREATE INDEX IF NOT EXISTS idx_corte_semanal_sucursal
    ON public.corte_semanal (sucursal_id, fecha_inicio, fecha_fin);
