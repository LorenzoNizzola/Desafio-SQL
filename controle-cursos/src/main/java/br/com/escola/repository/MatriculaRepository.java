package br.com.escola.repository;

import br.com.escola.model.Aluno;
import br.com.escola.model.Curso;
import br.com.escola.model.Matricula;
import br.com.escola.model.RelatorioEngajamento;
import br.com.escola.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.List;

public class MatriculaRepository
{
    public Matricula matricular(Long alunoId, Long cursoId, LocalDate data)
    {
        EntityManager em = JPAUtil.getEntityManager();
        try
        {
            em.getTransaction().begin();
            Aluno aluno = em.find(Aluno.class, alunoId);
            Curso curso = em.find(Curso.class, cursoId);
            if (aluno == null) throw new IllegalArgumentException("Aluno não encontrado (id " + alunoId + ").");
            if (curso == null) throw new IllegalArgumentException("Curso não encontrado (id " + cursoId + ").");

            Matricula matricula = new Matricula(aluno, curso, data);
            em.persist(matricula);
            em.getTransaction().commit();
            return matricula;
        }
        catch (RuntimeException e)
        {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        }
        finally
        {
            em.close();
        }
    }

    public boolean existe(Long alunoId, Long cursoId)
    {
        EntityManager em = JPAUtil.getEntityManager();
        try
        {
            Long total = em.createQuery(
                            "select count(m) from Matricula m where m.aluno.id = :a and m.curso.id = :c", Long.class)
                    .setParameter("a", alunoId)
                    .setParameter("c", cursoId)
                    .getSingleResult();
            return total > 0;
        }
        finally
        {
            em.close();
        }
    }

    public List<Matricula> listarTodas()
    {
        EntityManager em = JPAUtil.getEntityManager();
        try
        {
            return em.createQuery(
                    "select m from Matricula m join fetch m.aluno join fetch m.curso " +
                            "order by m.dataMatricula desc, m.id desc", Matricula.class).getResultList();
        }
        finally
        {
            em.close();
        }
    }

    @SuppressWarnings("unchecked")
    public List<RelatorioEngajamento> relatorioEngajamento()
    {
        EntityManager em = JPAUtil.getEntityManager();
        try
        {
            String sql = """
                    SELECT c.nome,
                           COUNT(m.id),
                           COALESCE(AVG(EXTRACT(YEAR FROM AGE(CURRENT_DATE, a.data_nascimento))), 0),
                           COUNT(CASE WHEN m.data_matricula >= CURRENT_DATE - 30 THEN 1 END)
                      FROM curso c
                      LEFT JOIN matricula m ON m.curso_id = c.id
                      LEFT JOIN aluno a ON a.id = m.aluno_id
                     GROUP BY c.id, c.nome
                     ORDER BY c.nome
                    """;
            List<Object[]> linhas = em.createNativeQuery(sql).getResultList();
            return linhas.stream()
                    .map(l -> new RelatorioEngajamento(
                            (String) l[0],
                            ((Number) l[1]).longValue(),
                            ((Number) l[2]).doubleValue(),
                            ((Number) l[3]).longValue()))
                    .toList();
        }
        finally
        {
            em.close();
        }
    }
}
