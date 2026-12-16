package br.com.logap.logitrack.dto;

import br.com.logap.logitrack.repository.projection.CronogramaManutencaoProjection;
import br.com.logap.logitrack.repository.projection.RankingUtilizacaoProjection;
import br.com.logap.logitrack.repository.projection.VolumeCategoriaProjection;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponseDTO(
    BigDecimal totalKmPercorrido,
    List<VolumeCategoriaProjection> volumePorCategoria,
    List<CronogramaManutencaoProjection> cronogramaManutencao,
    List<RankingUtilizacaoProjection> rankingUtilizacao,
    BigDecimal projecaoFinanceiraMesAtual
) {}
