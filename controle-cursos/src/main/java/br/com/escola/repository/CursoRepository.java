package br.com.escola.repository;

import br.com.escola.model.Curso;
import br.com.escola.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class CursoRepository
{
    public Curso salvar(Curso curso)
    {
        EntityManager em = JPAUtil.getEntityManager();
        try
        {
            em.getTransaction().begin();
            em.persist(curso);
            em.getTransaction().commit();
            return curso;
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

    public List<Curso> listar()
    {
        EntityManager em = JPAUtil.getEntityManager();
        try
        {
            return em.createQuery("select c from Curso c order by c.nome", Curso.class).getResultList();
        }
        finally
        {
            em.close();
        }
    }

    public Optional<Curso> buscarPorId(Long id)
    {
        EntityManager em = JPAUtil.getEntityManager();
        try
        {
            return Optional.ofNullable(em.find(Curso.class, id));
        }
        finally
        {
            em.close();
        }
    }

    public List<Curso> buscarPorNome(String trecho)
    {
        EntityManager em = JPAUtil.getEntityManager();
        try
        {
            return em.createQuery(
                            "select c from Curso c where lower(c.nome) like lower(:trecho) order by c.nome", Curso.class)
                    .setParameter("trecho", "%" + trecho + "%")
                    .getResultList();
        }
        finally
        {
            em.close();
        }
    }
}
