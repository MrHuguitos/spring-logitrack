package br.com.logap.logitrack.dto;

import br.com.logap.logitrack.model.TipoVeiculo;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VeiculoRequestDTO(
    @NotBlank(message = "A placa é obrigatória.")
    @Size(max = 8, message = "A placa deve ter no máximo 8 caracteres.")
    String placa,

    @NotBlank(message = "O modelo é obrigatório.")
    @Size(max = 50, message = "O modelo deve ter no máximo 50 caracteres.")
    String modelo,

    @NotNull(message = "O tipo do veículo (LEVE ou PESADO) é obrigatório.")
    TipoVeiculo tipo,

    @NotNull(message = "O ano de fabricação é obrigatório.")
    @Min(value = 1950, message = "Ano inválido.")
    @Max(value = 2027, message = "Ano inválido.")
    Integer ano
) {}