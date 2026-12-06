package br.com.escola.service;

import br.com.escola.model.Curso;
import br.com.escola.repository.CursoRepository;

import java.util.List;

public class CursoService
{
    private final CursoRepository repository = new CursoRepository();

    public Curso cadastrar(String nome, String descricao, int cargaHoraria)
    {
        if (nome == null || nome.isBlank())
        {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        if (cargaHoraria <= 0)
        {
            throw new IllegalArgumentException("A carga horária deve ser maior que zero.");
        }

        return repository.salvar(new Curso(nome.trim(), descricao == null ? null : descricao.trim(), cargaHoraria));
    }

    public List<Curso> listar()
    {
        return repository.listar();
    }

    public List<Curso> buscarPorNome(String trecho)
    {
        return repository.buscarPorNome(trecho.trim());
    }
}
