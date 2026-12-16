package br.com.logap.logitrack.repository;

import br.com.logap.logitrack.model.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VeiculoRepository extends JpaRepository<Veiculo, Integer> {
    List<Veiculo> findAllByOrderByPlacaAsc();
    boolean existsByPlacaIgnoreCase(String placa);
}
