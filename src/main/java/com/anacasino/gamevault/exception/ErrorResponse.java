package com.anacasino.gamevault.exception;

import java.util.List;
import java.util.Map;

//Gestión centralizada de errores en la API REST. Esta clase representa la estructura de la respuesta de error que se enviará al cliente cuando ocurra una excepción en el servidor.
public record ErrorResponse(
    //marca el momento en que ocurrió el error, útil para depuración y registro.
        String timestamp,
    //Código HTTP
        int status,
    //nombre corto
        String error,
    //mensaje para le cliente
        String message,
    //ruta afectada por el error, útil para identificar qué endpoint causó el problema.       
        String path,
        Map<String, List<String>> fields
) {
    public ErrorResponse(String timestamp, int status, String error, String message, String path) {
        this(timestamp, status, error, message, path, Map.of());
    }
}