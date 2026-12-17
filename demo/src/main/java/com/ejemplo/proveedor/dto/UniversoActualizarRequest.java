package com.ejemplo.proveedor.dto;

import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;

public record UniversoActualizarRequest(
    @NotNull @JsonAlias("R1") Integer r1,
    @NotNull @JsonAlias("R2") Integer r2,
    @NotNull @JsonAlias("R3") Integer r3,
    @NotNull @JsonAlias("R4") Integer r4,
    @NotNull @JsonAlias("R5") Integer r5,
    @NotNull @JsonAlias("R6") Integer r6,
    @JsonAlias("FECHA")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        LocalDate fecha,
    @NotNull @JsonAlias("BOLSE") Long bolse) {}
