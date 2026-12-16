package br.com.logap.logitrack.controller;

import br.com.logap.logitrack.dto.DashboardResponseDTO;
import br.com.logap.logitrack.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<DashboardResponseDTO> obterDashboard(
            @RequestParam(required = false) Integer veiculoId) {
        return ResponseEntity.ok(dashboardService.obterDadosDashboard(veiculoId));
    }
}