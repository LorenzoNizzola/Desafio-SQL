package br.com.escola.repository;

import br.com.escola.model.Aluno;
import br.com.escola.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class AlunoRepository
{
    public Aluno salvar(Aluno aluno)
    {
        EntityManager em = JPAUtil.getEntityManager();
        try
        {
            em.getTransaction().begin();
            em.persist(aluno);
            em.getTransaction().commit();
            return aluno;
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

    public List<Aluno> listar()
    {
        EntityManager em = JPAUtil.getEntityManager();
        try
        {
            return em.createQuery("select a from Aluno a order by a.nome", Aluno.class).getResultList();
        }
        finally
        {
            em.close();
        }
    }

    public Optional<Aluno> buscarPorId(Long id)
    {
        EntityManager em = JPAUtil.getEntityManager();
        try
        {
            return Optional.ofNullable(em.find(Aluno.class, id));
        }
        finally
        {
            em.close();
        }
    }

    public Optional<Aluno> buscarPorEmail(String email)
    {
        EntityManager em = JPAUtil.getEntityManager();
        try
        {
            return em.createQuery("select a from Aluno a where lower(a.email) = lower(:email)", Aluno.class)
                    .setParameter("email", email)
                    .getResultStream()
                    .findFirst();
        }
        finally
        {
            em.close();
        }
    }
}
