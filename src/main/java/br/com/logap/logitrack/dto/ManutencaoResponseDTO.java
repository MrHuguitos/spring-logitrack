package br.com.logap.logitrack.dto;

import br.com.logap.logitrack.model.Manutencao;
import br.com.logap.logitrack.model.StatusManutencao;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ManutencaoResponseDTO(
    Integer id,
    Integer veiculoId,
    String veiculoPlaca,
    String veiculoModelo,
    String solicitadoPor,
    LocalDate dataInicio,
    LocalDate dataFinalizacao,
    String tipoServico,
    BigDecimal custoEstimado,
    StatusManutencao status
) {
    public static ManutencaoResponseDTO fromEntity(Manutencao m) {
        return new ManutencaoResponseDTO(
            m.getId(), 
            m.getVeiculo().getId(), 
            m.getVeiculo().getPlaca(),
            m.getVeiculo().getModelo(),
            m.getUsuario() != null ? m.getUsuario().getNome() : "Sistema",
            m.getDataInicio(),
            m.getDataFinalizacao(),
            m.getTipoServico(),
            m.getCustoEstimado(),
            m.getStatus()
        );
    }
}