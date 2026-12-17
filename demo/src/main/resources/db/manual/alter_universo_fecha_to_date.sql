ALTER TABLE public."Universo"
    ALTER COLUMN fecha TYPE date
    USING CASE
        WHEN NULLIF(trim(fecha::text), '') IS NULL THEN NULL
        ELSE make_date(
            split_part(trim(fecha::text), '/', 3)::integer,
            split_part(trim(fecha::text), '/', 2)::integer,
            split_part(trim(fecha::text), '/', 1)::integer
        )
    END;
