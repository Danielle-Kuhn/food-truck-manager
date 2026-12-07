package com.food_truck.repository;

import com.food_truck.model.Usuario;
import com.food_truck.persistencia.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.Optional;

public class UsuarioRepository {

    public boolean existeAlgum() {
        EntityManager em = JPAUtil.getFactory().createEntityManager();

        try {
            return em.createQuery("SELECT COUNT(u) FROM Usuario u", Long.class)
                    .getSingleResult() > 0;

        } finally {
            em.close();
        }
    }

    public Optional<Usuario> buscarPorNome(String nome) {
        EntityManager em = JPAUtil.getFactory().createEntityManager();

        try {
            return em.createQuery(
                    "SELECT u FROM Usuario u " +
                    "WHERE LOWER(u.nomeUsuario) = LOWER(:nome)",
                    Usuario.class
            )
            .setParameter("nome", nome)
            .getResultList()
            .stream()
            .findFirst();

        } finally {
            em.close();
        }
    }

    public void salvar(Usuario usuario) {
        EntityManager em = JPAUtil.getFactory().createEntityManager();
        EntityTransaction transacao = em.getTransaction();

        try {
            transacao.begin();
            em.persist(usuario);
            transacao.commit();

        } catch (Exception e) {
            if (transacao.isActive()) {
                transacao.rollback();
            }
            throw new RuntimeException("Erro ao criar usuário.", e);

        } finally {
            em.close();
        }
    }
}
