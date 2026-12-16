package br.com.logap.logitrack.service;

import br.com.logap.logitrack.dto.DashboardResponseDTO;
import br.com.logap.logitrack.repository.ManutencaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final ManutencaoRepository manutencaoRepository;

    public DashboardService(ManutencaoRepository manutencaoRepository) {
        this.manutencaoRepository = manutencaoRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponseDTO obterDadosDashboard(Integer veiculoId) {
        return new DashboardResponseDTO(
            manutencaoRepository.buscarTotalKm(veiculoId),
            manutencaoRepository.buscarVolumePorCategoria(),
            manutencaoRepository.buscarCronogramaManutencao(),
            manutencaoRepository.buscarRankingUtilizacao(),
            manutencaoRepository.buscarProjecaoFinanceiraMesAtual()
        );
    }
}