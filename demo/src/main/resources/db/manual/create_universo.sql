CREATE TABLE IF NOT EXISTS public."Universo"
(
    numero_1 integer NOT NULL,
    numero_2 integer NOT NULL,
    numero_3 integer NOT NULL,
    numero_4 integer NOT NULL,
    numero_5 integer NOT NULL,
    numero_6 integer NOT NULL,
    indicador boolean DEFAULT false,
    fecha date,
    cantidad bigint DEFAULT 0,
    id bigserial NOT NULL,
    CONSTRAINT "Universo_pkey" PRIMARY KEY (id),
    CONSTRAINT uk_universo UNIQUE (numero_1, numero_2, numero_3, numero_4, numero_5, numero_6)
);
