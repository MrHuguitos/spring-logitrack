package br.com.logap.logitrack.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "manutencoes")
public class Manutencao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "data_finalizacao")
    private LocalDate dataFinalizacao;

    @Column(name = "tipo_servico", length = 100)
    private String tipoServico;

    @Column(name = "custo_estimado", precision = 10, scale = 2)
    private BigDecimal custoEstimado;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusManutencao status = StatusManutencao.PENDENTE;

    public Manutencao() {}

    public Integer getId() { 
        return id; 
    }
    public void setId(Integer id) { 
        this.id = id; 
    }

    public Usuario getUsuario() { 
        return usuario; 
    }
    public void setUsuario(Usuario usuario) { 
        this.usuario = usuario; 
    }

    public Veiculo getVeiculo() { 
        return veiculo; 
    }
    public void setVeiculo(Veiculo veiculo) { 
        this.veiculo = veiculo; 
    }

    public LocalDate getDataInicio() { 
        return dataInicio; 
    }
    public void setDataInicio(LocalDate dataInicio) { 
        this.dataInicio = dataInicio; 
    }

    public LocalDate getDataFinalizacao() { 
        return dataFinalizacao; 
    }
    public void setDataFinalizacao(LocalDate dataFinalizacao) { 
        this.dataFinalizacao = dataFinalizacao; 
    }

    public String getTipoServico() { 
        return tipoServico; 
    }
    public void setTipoServico(String tipoServico) { 
        this.tipoServico = tipoServico; 
    }

    public BigDecimal getCustoEstimado() { 
        return custoEstimado; 
    }
    public void setCustoEstimado(BigDecimal custoEstimado) { 
        this.custoEstimado = custoEstimado; 
    }

    public StatusManutencao getStatus() { 
        return status; 
    }
    public void setStatus(StatusManutencao status) { 
        this.status = status; 
    }
}