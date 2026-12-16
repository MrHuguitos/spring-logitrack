package br.com.logap.logitrack.repository;

import br.com.logap.logitrack.model.Manutencao;
import br.com.logap.logitrack.repository.projection.CronogramaManutencaoProjection;
import br.com.logap.logitrack.repository.projection.RankingUtilizacaoProjection;
import br.com.logap.logitrack.repository.projection.VolumeCategoriaProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ManutencaoRepository extends JpaRepository<Manutencao, Integer> {
    @Query("SELECT m FROM Manutencao m JOIN FETCH m.veiculo LEFT JOIN FETCH m.usuario ORDER BY m.dataInicio DESC")
    List<Manutencao> findAllComVeiculo();

    @Query("SELECT m FROM Manutencao m JOIN FETCH m.veiculo LEFT JOIN FETCH m.usuario WHERE m.id = :id")
    Optional<Manutencao> findByIdComVeiculo(@Param("id") Integer id);

    @Query("SELECT m FROM Manutencao m JOIN FETCH m.veiculo LEFT JOIN FETCH m.usuario WHERE m.usuario.id = :usuarioId ORDER BY m.dataInicio DESC")
    List<Manutencao> findAllByUsuarioIdComVeiculo(@Param("usuarioId") Integer usuarioId);
    
    @Query(value = "SELECT fn_total_km(CAST(:veiculoId AS INTEGER))", nativeQuery = true)
    BigDecimal buscarTotalKm(@Param("veiculoId") Integer veiculoId);

    @Query(value = "SELECT * FROM fn_volume_por_categoria()", nativeQuery = true)
    List<VolumeCategoriaProjection> buscarVolumePorCategoria();

    @Query(value = "SELECT * FROM fn_cronograma_manutencao()", nativeQuery = true)
    List<CronogramaManutencaoProjection> buscarCronogramaManutencao();

    @Query(value = "SELECT * FROM fn_ranking_utilizacao()", nativeQuery = true)
    List<RankingUtilizacaoProjection> buscarRankingUtilizacao();

    @Query(value = "SELECT fn_projecao_financeira_mes_atual()", nativeQuery = true)
    BigDecimal buscarProjecaoFinanceiraMesAtual();
}
