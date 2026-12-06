package br.com.escola.service;

import br.com.escola.model.Matricula;
import br.com.escola.model.RelatorioEngajamento;
import br.com.escola.repository.AlunoRepository;
import br.com.escola.repository.CursoRepository;
import br.com.escola.repository.MatriculaRepository;

import java.time.LocalDate;
import java.util.List;

public class MatriculaService
{
    private final MatriculaRepository matriculaRepository = new MatriculaRepository();
    private final AlunoRepository alunoRepository = new AlunoRepository();
    private final CursoRepository cursoRepository = new CursoRepository();

    public Matricula matricular(Long alunoId, Long cursoId)
    {
        if (alunoRepository.buscarPorId(alunoId).isEmpty())
        {
            throw new IllegalArgumentException("Aluno não encontrado (id " + alunoId + ").");
        }
        if (cursoRepository.buscarPorId(cursoId).isEmpty())
        {
            throw new IllegalArgumentException("Curso não encontrado (id " + cursoId + ").");
        }
        if (matriculaRepository.existe(alunoId, cursoId))
        {
            throw new IllegalArgumentException("Este aluno já está matriculado neste curso.");
        }

        return matriculaRepository.matricular(alunoId, cursoId, LocalDate.now());
    }

    public List<Matricula> listar()
    {
        return matriculaRepository.listarTodas();
    }

    public List<RelatorioEngajamento> relatorioEngajamento()
    {
        return matriculaRepository.relatorioEngajamento();
    }
}
