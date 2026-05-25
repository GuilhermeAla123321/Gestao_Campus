package pt.upt.pcu.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sensores")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Sensor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoSensor tipo;

    // EAGER para serialização direta pelo Jackson sem open-in-view
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "espaco_id")
    @JsonIgnoreProperties({"equipamentos", "createdAt", "hibernateLazyInitializer", "handler"})
    private Espaco espaco;

    @Column(name = "ultimo_valor", precision = 10, scale = 2)
    private BigDecimal ultimoValor;

    @Column(length = 20)
    private String unidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoSensor estado = EstadoSensor.ativo;

    @Column(name = "ultima_leitura")
    private LocalDateTime ultimaLeitura;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum TipoSensor { temperatura, energia, qualidade_ar, ocupacao }
    public enum EstadoSensor { ativo, inativo, alerta }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public TipoSensor getTipo() { return tipo; }
    public void setTipo(TipoSensor tipo) { this.tipo = tipo; }
    public Espaco getEspaco() { return espaco; }
    public void setEspaco(Espaco espaco) { this.espaco = espaco; }
    public BigDecimal getUltimoValor() { return ultimoValor; }
    public void setUltimoValor(BigDecimal ultimoValor) { this.ultimoValor = ultimoValor; }
    public String getUnidade() { return unidade; }
    public void setUnidade(String unidade) { this.unidade = unidade; }
    public EstadoSensor getEstado() { return estado; }
    public void setEstado(EstadoSensor estado) { this.estado = estado; }
    public LocalDateTime getUltimaLeitura() { return ultimaLeitura; }
    public void setUltimaLeitura(LocalDateTime ultimaLeitura) { this.ultimaLeitura = ultimaLeitura; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
