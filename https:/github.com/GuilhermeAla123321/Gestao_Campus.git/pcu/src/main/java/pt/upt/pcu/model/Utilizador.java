package pt.upt.pcu.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "utilizadores")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Utilizador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 100)
    private String apelido;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @JsonIgnore  // Nunca enviar o hash da password ao cliente
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoUtilizador tipo = TipoUtilizador.estudante;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoUtilizador estado = EstadoUtilizador.ativo;

    @Column(name = "ultimo_acesso")
    private LocalDateTime ultimoAcesso;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum TipoUtilizador { estudante, docente, funcionario, administrador }
    public enum EstadoUtilizador { ativo, inativo }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getApelido() { return apelido; }
    public void setApelido(String apelido) { this.apelido = apelido; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public TipoUtilizador getTipo() { return tipo; }
    public void setTipo(TipoUtilizador tipo) { this.tipo = tipo; }
    public EstadoUtilizador getEstado() { return estado; }
    public void setEstado(EstadoUtilizador estado) { this.estado = estado; }
    public LocalDateTime getUltimoAcesso() { return ultimoAcesso; }
    public void setUltimoAcesso(LocalDateTime ultimoAcesso) { this.ultimoAcesso = ultimoAcesso; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
