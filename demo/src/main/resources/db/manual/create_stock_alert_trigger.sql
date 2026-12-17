CREATE OR REPLACE FUNCTION public.notify_stock_alert()
RETURNS trigger
LANGUAGE plpgsql
AS $$
DECLARE
    should_notify BOOLEAN := FALSE;
BEGIN
    IF NEW.stock <= NEW.stock_min THEN
        IF TG_OP = 'INSERT' THEN
            should_notify := TRUE;
        ELSE
            should_notify :=
                (
                    NEW.stock <= NEW.stock_min
                    AND (
                        OLD.stock > OLD.stock_min
                        OR NEW.stock_min IS DISTINCT FROM OLD.stock_min
                    )
                )
                OR (NEW.stock <= 0 AND OLD.stock > 0);
        END IF;
    END IF;

    IF should_notify THEN
        PERFORM pg_notify(
            'stock_alert',
            jsonb_build_object(
                'severity', CASE WHEN NEW.stock <= 0 THEN 'critical' ELSE 'warning' END,
                'id_producto', NEW.id_producto,
                'codigo_producto', NEW.codigo_producto,
                'nombre', NEW.nombre,
                'stock_actual', NEW.stock,
                'stock_min', NEW.stock_min,
                'id_proveedor', NEW.id_proveedor,
                'mensaje', 'El producto alcanzó o está por debajo del stock mínimo'
            )::text
        );
    END IF;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_inventarios_stock_alert ON public.inventarios;

CREATE TRIGGER trg_inventarios_stock_alert
AFTER INSERT OR UPDATE OF stock, stock_min
ON public.inventarios
FOR EACH ROW
EXECUTE FUNCTION public.notify_stock_alert();
