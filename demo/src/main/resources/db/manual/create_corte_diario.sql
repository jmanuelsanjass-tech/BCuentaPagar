CREATE TABLE IF NOT EXISTS public.corte_diario (
    corte_diario_id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    turno_id              BIGINT NOT NULL REFERENCES public.turno(turno_id),
    caja_id               INTEGER NOT NULL REFERENCES public.caja(caja_id),
    fecha_corte           DATE NOT NULL,
    fondo_inicial         NUMERIC(12,2) NOT NULL,
    total_ventas_efectivo NUMERIC(12,2) NOT NULL DEFAULT 0,
    total_ventas_tarjeta  NUMERIC(12,2) NOT NULL DEFAULT 0,
    total_ventas_transf   NUMERIC(12,2) NOT NULL DEFAULT 0,
    total_ventas_qr       NUMERIC(12,2) NOT NULL DEFAULT 0,
    total_entradas        NUMERIC(12,2) NOT NULL DEFAULT 0,
    total_devoluciones    NUMERIC(12,2) NOT NULL DEFAULT 0,
    total_gastos          NUMERIC(12,2) NOT NULL DEFAULT 0,
    total_retiros         NUMERIC(12,2) NOT NULL DEFAULT 0,
    efectivo_esperado     NUMERIC(12,2) NOT NULL,
    efectivo_contado      NUMERIC(12,2) NOT NULL,
    diferencia            NUMERIC(12,2) NOT NULL,
    semaforo              VARCHAR(8) NOT NULL CHECK (semaforo IN ('VERDE', 'AMARILLO', 'ROJO')),
    observaciones         VARCHAR(200),
    hash_integridad       VARCHAR(64) NOT NULL,
    fecha_registro        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (turno_id)
);

CREATE INDEX IF NOT EXISTS idx_corte_diario_caja_fecha ON public.corte_diario (caja_id, fecha_corte);
