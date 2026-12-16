package br.com.logap.logitrack.service;

import br.com.logap.logitrack.model.Usuario;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import br.com.logap.logitrack.dto.ManutencaoRequestDTO;
import br.com.logap.logitrack.dto.ManutencaoResponseDTO;
import br.com.logap.logitrack.exception.RegraNegocioException;
import br.com.logap.logitrack.model.CargoUsuario;
import br.com.logap.logitrack.model.Manutencao;
import br.com.logap.logitrack.model.StatusManutencao;
import br.com.logap.logitrack.model.Veiculo;
import br.com.logap.logitrack.repository.ManutencaoRepository;
import br.com.logap.logitrack.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ManutencaoService {
    private final ManutencaoRepository manutencaoRepository;
    private final VeiculoRepository veiculoRepository;

    public ManutencaoService(ManutencaoRepository manutencaoRepository, VeiculoRepository veiculoRepository) {
        this.manutencaoRepository = manutencaoRepository;
        this.veiculoRepository = veiculoRepository;
    }

    @Transactional(readOnly = true)
    public List<ManutencaoResponseDTO> listarTodas() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.getPrincipal() instanceof Usuario usuarioLogado && usuarioLogado.getCargo() == CargoUsuario.OPERADOR) {
            return manutencaoRepository.findAllByUsuarioIdComVeiculo(usuarioLogado.getId())
                .stream()
                .map(ManutencaoResponseDTO::fromEntity)
                .toList();
        }

        return manutencaoRepository.findAllComVeiculo()
            .stream()
            .map(ManutencaoResponseDTO::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public ManutencaoResponseDTO buscarPorId(Integer id) {
        Manutencao manutencao = manutencaoRepository.findByIdComVeiculo(id)
            .orElseThrow(() -> new RegraNegocioException("Manutenção não encontrada com ID: " + id));
        return ManutencaoResponseDTO.fromEntity(manutencao);
    }

    @Transactional
    public ManutencaoResponseDTO criar(ManutencaoRequestDTO dto) {
        validarDatas(dto);
        Veiculo veiculo = buscarVeiculo(dto.veiculoId());
        Manutencao manutencao = new Manutencao();

        manutencao.setVeiculo(veiculo);
        manutencao.setDataInicio(dto.dataInicio());
        manutencao.setDataFinalizacao(dto.dataFinalizacao());
        manutencao.setTipoServico(dto.tipoServico());
        manutencao.setCustoEstimado(dto.custoEstimado());
        manutencao.setStatus(dto.status() != null ? dto.status() : StatusManutencao.PENDENTE);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        if (auth != null && auth.getPrincipal() instanceof Usuario usuarioLogado) {
            manutencao.setUsuario(usuarioLogado);
            
            if (usuarioLogado.getCargo() == CargoUsuario.OPERADOR) {
                manutencao.setStatus(StatusManutencao.PENDENTE);
            }
        }

        Manutencao salva = manutencaoRepository.save(manutencao);
        return ManutencaoResponseDTO.fromEntity(salva);
    }

    @Transactional
    public ManutencaoResponseDTO atualizar(Integer id, ManutencaoRequestDTO dto) {
        validarDatas(dto);
        Manutencao manutencao = manutencaoRepository.findByIdComVeiculo(id)
            .orElseThrow(() -> new RegraNegocioException("Manutenção não encontrada com ID: " + id));
        Veiculo veiculo = buscarVeiculo(dto.veiculoId());

        manutencao.setVeiculo(veiculo);
        manutencao.setDataInicio(dto.dataInicio());
        manutencao.setDataFinalizacao(dto.dataFinalizacao());
        manutencao.setTipoServico(dto.tipoServico());
        manutencao.setCustoEstimado(dto.custoEstimado());
        if (dto.status() != null) {
            manutencao.setStatus(dto.status());
        }

        Manutencao atualizada = manutencaoRepository.save(manutencao);
        return ManutencaoResponseDTO.fromEntity(atualizada);
    }

    @Transactional
    public void deletar(Integer id) {
        if (!manutencaoRepository.existsById(id)) {
            throw new RegraNegocioException("Manutenção não encontrada com ID: " + id);
        }
        manutencaoRepository.deleteById(id);
    }

    private Veiculo buscarVeiculo(Integer veiculoId) {
        return veiculoRepository.findById(veiculoId)
            .orElseThrow(() -> new RegraNegocioException("Veículo não encontrado com ID: " + veiculoId));
    }

    private void validarDatas(ManutencaoRequestDTO dto) {
        if (dto.dataFinalizacao() != null && dto.dataFinalizacao().isBefore(dto.dataInicio())) {
            throw new RegraNegocioException("A data de finalização não pode ser anterior à data de início.");
        }
    }
}