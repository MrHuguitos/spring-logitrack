package br.com.logap.logitrack.dto;

import br.com.logap.logitrack.model.TipoVeiculo;
import br.com.logap.logitrack.model.Veiculo;

public record VeiculoResponseDTO(
    Integer id,
    String placa,
    String modelo,
    TipoVeiculo tipo,
    Integer ano
) {
    public static VeiculoResponseDTO fromEntity(Veiculo v) {
        return new VeiculoResponseDTO(
            v.getId(), 
            v.getPlaca(), 
            v.getModelo(), 
            v.getTipo(), 
            v.getAno()
        );
    }
}