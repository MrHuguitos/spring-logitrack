package br.com.logap.logitrack.dto;

import br.com.logap.logitrack.model.CargoUsuario;

public record AuthResponseDTO(
    String token,
    Integer id,
    String nome,
    String email,
    CargoUsuario cargo
) {}
