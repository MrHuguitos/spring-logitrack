package br.com.logap.logitrack.repository.projection;

import java.math.BigDecimal;

public interface RankingUtilizacaoProjection {
    Integer getVeiculoId();
    String getPlaca();
    String getModelo();
    String getTipo();
    BigDecimal getKmAcumulada();
}