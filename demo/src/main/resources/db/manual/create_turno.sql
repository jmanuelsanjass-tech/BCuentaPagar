CREATE TABLE IF NOT EXISTS public.turno (
    turno_id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    caja_id          INTEGER NOT NULL REFERENCES public.caja(caja_id),
    usuario_apertura VARCHAR(20) NOT NULL,
    usuario_cierre   VARCHAR(20),
    fecha_apertura   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    fecha_cierre     TIMESTAMPTZ,
    fondo_inicial    NUMERIC(12,2) NOT NULL,
    estado           VARCHAR(10) NOT NULL DEFAULT 'ABIERTO'
                     CHECK (estado IN ('ABIERTO', 'CERRADO')),
    es_corte_z       BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX IF NOT EXISTS idx_turno_caja_estado ON public.turno (caja_id, estado);
CREATE INDEX IF NOT EXISTS idx_turno_fecha_apertura ON public.turno (fecha_apertura);
