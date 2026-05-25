package pt.upt.pcu.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "parques_estacionamento")
public class ParqueEstacionamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(name = "total_lugares", nullable = false)
    private int totalLugares;

    @Column(name = "lugares_livres", nullable = false)
    private int lugaresLivres;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getTotalLugares() { return totalLugares; }
    public void setTotalLugares(int totalLugares) { this.totalLugares = totalLugares; }
    public int getLugaresLivres() { return lugaresLivres; }
    public void setLugaresLivres(int lugaresLivres) { this.lugaresLivres = lugaresLivres; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
