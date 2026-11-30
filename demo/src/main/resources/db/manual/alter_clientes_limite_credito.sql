ALTER TABLE public.clientes
    ADD COLUMN IF NOT EXISTS limite_credito NUMERIC(18,2) NOT NULL DEFAULT 0;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'chk_limite_credito'
          AND conrelid = 'public.clientes'::regclass
    ) THEN
        ALTER TABLE public.clientes
            ADD CONSTRAINT chk_limite_credito CHECK (limite_credito >= 0);
    END IF;
END
$$;
