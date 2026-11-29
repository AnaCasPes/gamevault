package com.anacasino.gamevault.seguridad;

public record LoginResponseDTO(String accessToken, String tokenType, long expiresInSeconds) {}