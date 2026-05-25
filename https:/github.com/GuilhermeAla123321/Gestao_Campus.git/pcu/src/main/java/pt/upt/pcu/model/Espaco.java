package pt.upt.pcu.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "espacos")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Espaco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEspaco tipo;

    @Column(nullable = false, length = 30)
    private String piso;

    @Column(nullable = false, length = 50)
    private String edificio;

    @Column(nullable = false)
    private int capacidade;

    @Column(columnDefinition = "TEXT")
    private String equipamentos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoEspaco estado = EstadoEspaco.disponivel;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum TipoEspaco { sala, laboratorio }
    public enum EstadoEspaco { disponivel, ocupado, manutencao }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public TipoEspaco getTipo() { return tipo; }
    public void setTipo(TipoEspaco tipo) { this.tipo = tipo; }
    public String getPiso() { return piso; }
    public void setPiso(String piso) { this.piso = piso; }
    public String getEdificio() { return edificio; }
    public void setEdificio(String edificio) { this.edificio = edificio; }
    public int getCapacidade() { return capacidade; }
    public void setCapacidade(int capacidade) { this.capacidade = capacidade; }
    public String getEquipamentos() { return equipamentos; }
    public void setEquipamentos(String equipamentos) { this.equipamentos = equipamentos; }
    public EstadoEspaco getEstado() { return estado; }
    public void setEstado(EstadoEspaco estado) { this.estado = estado; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
