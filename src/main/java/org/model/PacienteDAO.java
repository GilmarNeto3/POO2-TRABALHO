package org.dao;

import org.model.Paciente;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAO {

    private final Path caminho = Paths.get("pacientes.csv");

    // FORMATO BR
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public PacienteDAO() {
        if (!Files.exists(caminho)) {
            try {
                Files.createFile(caminho);

                // Criar cabeçalho no arquivo novo
                try (BufferedWriter bw = Files.newBufferedWriter(caminho)) {
                    bw.write("id;nome;cpf;data_nascimento;telefone");
                    bw.newLine();
                }

            } catch (IOException e) {
                throw new RuntimeException("Erro ao criar arquivo CSV!", e);
            }
        }
    }

    // -----------------------------------------------------
    // Gerar novo ID
    // -----------------------------------------------------
    private int gerarNovoId() {
        List<Paciente> lista = listarPacientes();
        if (lista.isEmpty()) return 1;
        return lista.get(lista.size() - 1).getId() + 1;
    }

    // -----------------------------------------------------
    // SALVAR
    // -----------------------------------------------------
    public void salvarPaciente(Paciente paciente) {
        paciente.setId(gerarNovoId());

        try (BufferedWriter bw = Files.newBufferedWriter(caminho, StandardOpenOption.APPEND)) {
            bw.write(paciente.getId() + ";" +
                    paciente.getNome() + ";" +
                    paciente.getCpf() + ";" +
                    paciente.getDataNascimento().format(formatter) + ";" +
                    paciente.getTelefone());
            bw.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar paciente!", e);
        }
    }

    // -----------------------------------------------------
    // LISTAR
    // -----------------------------------------------------
    public List<Paciente> listarPacientes() {
        List<Paciente> lista = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader("pacientes.csv"))) {

            String linha;

            // ⚠️ PULAR CABEÇALHO
            br.readLine();

            while ((linha = br.readLine()) != null) {

                if (linha.trim().isEmpty()) continue;

                String[] campos = linha.split(";");

                if (campos.length < 5) continue;

                Paciente p = new Paciente();
                p.setId(Integer.parseInt(campos[0]));
                p.setNome(campos[1]);
                p.setCpf(campos[2]);
                p.setDataNascimento(LocalDate.parse(campos[3], formatter));
                p.setTelefone(campos[4]);

                lista.add(p);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }


    // -----------------------------------------------------
    // BUSCAR POR NOME
    // -----------------------------------------------------
    public List<Paciente> buscarPacientePorNome(String nomeBusca) {
        List<Paciente> resultado = new ArrayList<>();

        for (Paciente p : listarPacientes()) {
            if (p.getNome().toLowerCase().contains(nomeBusca.toLowerCase())) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    // -----------------------------------------------------
    // ATUALIZAR
    // -----------------------------------------------------
    public void atualizarPaciente(Paciente pacienteAtualizado) {
        List<Paciente> lista = listarPacientes();

        try (BufferedWriter bw = Files.newBufferedWriter(caminho)) {

            bw.write("id;nome;cpf;data_nascimento;telefone");
            bw.newLine();

            for (Paciente p : lista) {
                if (p.getId() == pacienteAtualizado.getId()) {
                    p = pacienteAtualizado;
                }

                bw.write(p.getId() + ";" +
                        p.getNome() + ";" +
                        p.getCpf() + ";" +
                        p.getDataNascimento().format(formatter) + ";" +
                        p.getTelefone());
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao atualizar paciente!", e);
        }
    }

    // -----------------------------------------------------
    // EXCLUIR
    // -----------------------------------------------------
    public void excluirPaciente(int id) {
        List<Paciente> lista = listarPacientes();

        try (BufferedWriter bw = Files.newBufferedWriter(caminho)) {

            bw.write("id;nome;cpf;data_nascimento;telefone");
            bw.newLine();

            for (Paciente p : lista) {
                if (p.getId() != id) {
                    bw.write(p.getId() + ";" +
                            p.getNome() + ";" +
                            p.getCpf() + ";" +
                            p.getDataNascimento().format(formatter) + ";" +
                            p.getTelefone());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao excluir paciente!", e);
        }
    }
}
