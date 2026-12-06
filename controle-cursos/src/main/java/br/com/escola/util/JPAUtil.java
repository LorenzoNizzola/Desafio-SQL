package br.com.escola.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public final class JPAUtil
{
    private static EntityManagerFactory emf;

    private JPAUtil() { }

    private static synchronized EntityManagerFactory factory()
    {
        if (emf == null)
        {
            Map<String, String> props = new HashMap<>();
            sobrescrever(props, "DB_URL", "jakarta.persistence.jdbc.url");
            sobrescrever(props, "DB_USER", "jakarta.persistence.jdbc.user");
            sobrescrever(props, "DB_PASSWORD", "jakarta.persistence.jdbc.password");
            emf = Persistence.createEntityManagerFactory("school", props);
        }
        return emf;
    }

    private static void sobrescrever(Map<String, String> props, String env, String chave)
    {
        String valor = System.getenv(env);
        if (valor != null && !valor.isBlank())
        {
            props.put(chave, valor);
        }
    }

    public static EntityManager getEntityManager()
    {
        return factory().createEntityManager();
    }

    public static synchronized void fechar()
    {
        if (emf != null && emf.isOpen())
        {
            emf.close();
        }
    }
}
