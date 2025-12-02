package org.dao;

import jakarta.persistence.*;
import org.model.Paciente;

import java.util.List;

public class PacienteDAO {

    private static final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("un-jpa");

    // -----------------------------------------------------
    // SALVAR
    // -----------------------------------------------------
    public void salvarPaciente(Paciente paciente) {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();
            em.persist(paciente);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    // -----------------------------------------------------
    // LISTAR TODOS
    // -----------------------------------------------------
    public List<Paciente> listarPacientes() {
        EntityManager em = emf.createEntityManager();
        List<Paciente> lista = null;

        try {
            lista = em.createQuery("FROM Paciente", Paciente.class).getResultList();
        } finally {
            em.close();
        }

        return lista;
    }

    // -----------------------------------------------------
    // BUSCAR POR NOME
    // -----------------------------------------------------
    public List<Paciente> buscarPacientePorNome(String nomeBusca) {
        EntityManager em = emf.createEntityManager();
        List<Paciente> lista = null;

        try {
            lista = em.createQuery(
                            "FROM Paciente p WHERE LOWER(p.nome) LIKE LOWER(:nome)",
                            Paciente.class)
                    .setParameter("nome", "%" + nomeBusca + "%")
                    .getResultList();
        } finally {
            em.close();
        }

        return lista;
    }

    // -----------------------------------------------------
    // BUSCAR POR ID
    // -----------------------------------------------------
    public Paciente buscarPorId(int id) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.find(Paciente.class, id);
        } finally {
            em.close();
        }
    }

    // -----------------------------------------------------
    // ATUALIZAR
    // -----------------------------------------------------
    public void atualizarPaciente(Paciente paciente) {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();
            em.merge(paciente);   // <- substitui sua lógica inteira de reescrever CSV
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    // -----------------------------------------------------
    // EXCLUIR
    // -----------------------------------------------------
    public void excluirPaciente(int id) {
        EntityManager em = emf.createEntityManager();

        try {
            Paciente paciente = em.find(Paciente.class, id);

            if (paciente != null) {
                em.getTransaction().begin();
                em.remove(paciente);
                em.getTransaction().commit();
            }

        } finally {
            em.close();
        }
    }
}
