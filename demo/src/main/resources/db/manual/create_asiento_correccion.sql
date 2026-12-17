CREATE TABLE IF NOT EXISTS public.asiento_correccion (
    asiento_id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tipo_corte    VARCHAR(6) NOT NULL CHECK (tipo_corte IN ('Z', 'S', 'M')),
    corte_id      BIGINT NOT NULL,
    monto         NUMERIC(12,2) NOT NULL,
    motivo        VARCHAR(200) NOT NULL,
    autorizo      VARCHAR(20) NOT NULL,
    fecha_asiento TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_asiento_corte
    ON public.asiento_correccion (tipo_corte, corte_id);
