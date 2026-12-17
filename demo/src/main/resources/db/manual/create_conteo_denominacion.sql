CREATE TABLE IF NOT EXISTS public.conteo_denominacion (
    conteo_id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    turno_id     BIGINT NOT NULL REFERENCES public.turno(turno_id),
    denominacion NUMERIC(10,2) NOT NULL,
    tipo         VARCHAR(6) NOT NULL CHECK (tipo IN ('BILLETE', 'MONEDA')),
    piezas       INTEGER NOT NULL CHECK (piezas >= 0),
    subtotal     NUMERIC(12,2) NOT NULL,
    UNIQUE (turno_id, denominacion, tipo)
);

CREATE INDEX IF NOT EXISTS idx_conteo_turno ON public.conteo_denominacion (turno_id);
