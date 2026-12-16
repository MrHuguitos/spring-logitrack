package br.com.logap.logitrack.controller;

import br.com.logap.logitrack.dto.VeiculoRequestDTO;
import br.com.logap.logitrack.dto.VeiculoResponseDTO;
import br.com.logap.logitrack.model.Veiculo;
import br.com.logap.logitrack.service.VeiculoService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/veiculos")
public class VeiculoController {
    private final VeiculoService veiculoService;

    public VeiculoController(VeiculoService veiculoService) {
        this.veiculoService = veiculoService;
    }

    @GetMapping
    public ResponseEntity<List<VeiculoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(veiculoService.listarTodos());
    }

    @PostMapping
    public ResponseEntity<Veiculo> criar(@Valid @RequestBody VeiculoRequestDTO dto) {
        Veiculo v = veiculoService.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(v);
    }
}