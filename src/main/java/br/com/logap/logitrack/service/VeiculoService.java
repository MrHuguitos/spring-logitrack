package br.com.logap.logitrack.service;

import br.com.logap.logitrack.dto.VeiculoRequestDTO;
import br.com.logap.logitrack.dto.VeiculoResponseDTO;
import br.com.logap.logitrack.exception.RegraNegocioException;
import br.com.logap.logitrack.model.Veiculo;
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

    @Transactional
    public Veiculo criar(VeiculoRequestDTO dto) {
        String placaNormalizada = dto.placa().trim().toUpperCase();

        if (veiculoRepository.existsByPlacaIgnoreCase(placaNormalizada)) {
            throw new RegraNegocioException("Já existe um veículo cadastrado com a placa " + placaNormalizada + ".");
        }

        Veiculo v = new Veiculo();
        v.setPlaca(placaNormalizada);
        v.setModelo(dto.modelo().trim());
        v.setTipo(dto.tipo());
        v.setAno(dto.ano());

        return veiculoRepository.save(v);
    }
}