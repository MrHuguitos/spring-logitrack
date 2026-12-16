package br.com.logap.logitrack.repository.projection;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface CronogramaManutencaoProjection {
    Integer getId();
    Integer getVeiculoId();
    String getPlaca();
    String getModelo();
    LocalDate getDataInicio();
    LocalDate getDataFinalizacao();
    String getTipoServico();
    BigDecimal getCustoEstimado();
    String getStatus();
}