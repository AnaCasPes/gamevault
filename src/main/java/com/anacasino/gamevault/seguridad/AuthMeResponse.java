package com.anacasino.gamevault.seguridad;

import java.util.List;

public record AuthMeResponse(String username, List<String> roles) {}