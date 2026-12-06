package br.com.escola.model;

import jakarta.persistence.*;

@Entity
@Table(name = "curso")
public class Curso
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 500)
    private String descricao;

    @Column(name = "carga_horaria", nullable = false)
    private int cargaHoraria;

    public Curso() { }

    public Curso(String nome, String descricao, int cargaHoraria)
    {
        this.nome = nome;
        this.descricao = descricao;
        this.cargaHoraria = cargaHoraria;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public int getCargaHoraria() { return cargaHoraria; }
    public void setCargaHoraria(int cargaHoraria) { this.cargaHoraria = cargaHoraria; }

    @Override
    public String toString()
    {
        return String.format("[%d] %s | %dh | %s", id, nome, cargaHoraria,
                descricao == null || descricao.isBlank() ? "(sem descrição)" : descricao);
    }
}
