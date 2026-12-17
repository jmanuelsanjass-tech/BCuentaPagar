CREATE TABLE IF NOT EXISTS public.corte_mensual (
    corte_mensual_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sucursal_id      INTEGER NOT NULL,
    anio             INTEGER NOT NULL CHECK (anio >= 2000),
    mes              INTEGER NOT NULL CHECK (mes BETWEEN 1 AND 12),
    total_ventas     NUMERIC(14,2) NOT NULL DEFAULT 0,
    total_diferencia NUMERIC(12,2) NOT NULL DEFAULT 0,
    total_gastos     NUMERIC(12,2) NOT NULL DEFAULT 0,
    base_fiscal      NUMERIC(14,2) NOT NULL DEFAULT 0,
    facturado        NUMERIC(14,2) NOT NULL DEFAULT 0,
    cobrado          NUMERIC(14,2) NOT NULL DEFAULT 0,
    hash_integridad  VARCHAR(64) NOT NULL,
    fecha_registro   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (sucursal_id, anio, mes)
);

CREATE INDEX IF NOT EXISTS idx_corte_mensual_sucursal
    ON public.corte_mensual (sucursal_id, anio, mes);
