package br.com.logap.logitrack.service;

import br.com.logap.logitrack.dto.VeiculoResponseDTO;
import br.com.logap.logitrack.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VeiculoService {
    private final VeiculoRepository veiculoRepository;

    public VeiculoService(VeiculoRepository veiculoRepository) {
        this.veiculoRepository = veiculoRepository;
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponseDTO> listarTodos() {
        return veiculoRepository.findAllByOrderByPlacaAsc()
            .stream()
            .map(VeiculoResponseDTO::fromEntity)
            .toList();
    }
}