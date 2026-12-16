package br.com.logap.logitrack.model;
import jakarta.persistence.*;

@Entity
@Table(name = "veiculos")
public class Veiculo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 10)
    private String placa;

    @Column(nullable = false, length = 50)
    private String modelo;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TipoVeiculo tipo;

    private Integer ano;

    public Veiculo() {}

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }

    public String getPlaca() { 
        return placa; 
    }
    public void setPlaca(String placa) { 
        this.placa = placa; 
    }

    public String getModelo() { 
        return modelo; 
    }
    public void setModelo(String modelo) { 
        this.modelo = modelo; 
    }

    public TipoVeiculo getTipo() { 
        return tipo; 
    }
    public void setTipo(TipoVeiculo tipo) { 
        this.tipo = tipo; 
    }

    public Integer getAno() { 
        return ano; 
    }
    public void setAno(Integer ano) { 
        this.ano = ano; 
    }
}