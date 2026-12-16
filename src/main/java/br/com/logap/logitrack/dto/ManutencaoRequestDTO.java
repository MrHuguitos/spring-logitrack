package br.com.logap.logitrack.dto;

import br.com.logap.logitrack.model.StatusManutencao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ManutencaoRequestDTO(
    @NotNull(message = "O veículo é obrigatório")
    Integer veiculoId,

    @NotNull(message = "A data de início é obrigatória")
    LocalDate dataInicio,

    LocalDate dataFinalizacao,

    @NotBlank(message = "O tipo de serviço é obrigatório")
    String tipoServico,

    @NotNull(message = "O custo estimado é obrigatório")
    @PositiveOrZero(message = "O custo estimado não pode ser negativo")
    BigDecimal custoEstimado,

    StatusManutencao status
) {} 
