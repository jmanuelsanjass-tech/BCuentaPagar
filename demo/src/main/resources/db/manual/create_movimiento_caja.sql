CREATE TABLE IF NOT EXISTS public.movimiento_caja (
    movimiento_id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    turno_id         BIGINT NOT NULL REFERENCES public.turno(turno_id),
    caja_id          INTEGER NOT NULL REFERENCES public.caja(caja_id),
    tipo_movimiento  VARCHAR(20) NOT NULL CHECK (tipo_movimiento IN (
        'VENTA_EFECTIVO', 'ENTRADA_EXTRA', 'DEVOLUCION',
        'GASTO', 'RETIRO', 'PAGO_PROVEEDOR'
    )),
    monto            NUMERIC(12,2) NOT NULL CHECK (monto > 0),
    signo            CHAR(1) NOT NULL CHECK (signo IN ('+', '-')),
    concepto         VARCHAR(100),
    comprobante      VARCHAR(50),
    usuario_registro VARCHAR(20) NOT NULL,
    autorizo         VARCHAR(20),
    fecha_movimiento TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_mov_turno ON public.movimiento_caja (turno_id);
CREATE INDEX IF NOT EXISTS idx_mov_turno_tipo ON public.movimiento_caja (turno_id, tipo_movimiento);
CREATE INDEX IF NOT EXISTS idx_mov_fecha ON public.movimiento_caja (fecha_movimiento);
