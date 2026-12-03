package com.anacasino.gamevault.catalogo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record VideojuegoResponseDTO(
        Long id,
        String titulo,
        BigDecimal precio,
        LocalDate fechaLanzamiento,
        String nombreEstudio,

        //DETALLES DE PLATAFORMA: JSONB para almacenar los detalles de la plataforma, como requisitos del sistema, características, etc.
        Map<String, Object> detallesPlataforma
) {}
