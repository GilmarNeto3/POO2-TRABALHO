package org.dao;

import jakarta.persistence.*;
import org.model.Despesa;

import java.util.List;

public class DespesaDAO {

    private final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("un-jpa");

    private EntityManager getManager() {
        return emf.createEntityManager();
    }

    // ---------------------------------------
    // SALVAR
    // ---------------------------------------
    public void salvarDespesa(Despesa d) {
        EntityManager em = getManager();
        try {
            em.getTransaction().begin();
            em.persist(d);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    // ---------------------------------------
    // LISTAR
    // ---------------------------------------
    public List<Despesa> listarDespesas() {
        EntityManager em = getManager();
        try {
            return em.createQuery("SELECT d FROM Despesa d ORDER BY d.id", Despesa.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ---------------------------------------
    // ATUALIZAR
    // ---------------------------------------
    public void atualizarDespesa(Despesa d) {
        EntityManager em = getManager();
        try {
            em.getTransaction().begin();
            em.merge(d);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    // ---------------------------------------
    // EXCLUIR
    // ---------------------------------------
    public void excluirDespesa(int id) {
        EntityManager em = getManager();
        try {
            Despesa d = em.find(Despesa.class, id);
            if (d != null) {
                em.getTransaction().begin();
                em.remove(d);
                em.getTransaction().commit();
            }
        } finally {
            em.close();
        }
    }

    // ---------------------------------------
    // TOTAL
    // ---------------------------------------
    public double calcularTotalDespesas() {
        EntityManager em = getManager();
        try {
            Double total = em.createQuery(
                            "SELECT COALESCE(SUM(d.valor), 0) FROM Despesa d", Double.class)
                    .getSingleResult();
            return total != null ? total : 0;
        } finally {
            em.close();
        }
    }
}
