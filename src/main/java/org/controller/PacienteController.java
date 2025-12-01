package org.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import javafx.scene.control.TextFormatter;
import org.dao.PacienteDAO;
import org.model.Paciente;

import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

public class PacienteController {

    // CAMPOS DO FORMULÁRIO
    @FXML private TextField txtId;
    @FXML private TextField txtNome;
    @FXML private TextField txtCpf;
    @FXML private DatePicker dateNascimento;
    @FXML private TextField txtTelefone;
    @FXML private Label lblErro;

    // TABELA
    @FXML private TableView<Paciente> tabelaPacientes;
    @FXML private TableColumn<Paciente, Integer> colId;
    @FXML private TableColumn<Paciente, String> colNome;
    @FXML private TableColumn<Paciente, String> colCpf;
    @FXML private TableColumn<Paciente, LocalDate> colNascimento;
    @FXML private TableColumn<Paciente, String> colTelefone;

    private PacienteDAO dao = new PacienteDAO();

    private enum Modo { NORMAL, BUSCAR, EXCLUIR }
    private Modo modoAtual = Modo.NORMAL;

    // ============================================================
    // INIT
    // ============================================================
    @FXML
    public void initialize() {

        // Colunas
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colCpf.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCpf()));

        DateTimeFormatter formatBR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        colNascimento.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDataNascimento()));
        colNascimento.setCellFactory(column -> new TableCell<Paciente, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.format(formatBR));
            }
        });

        colTelefone.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefone()));

        configurarDatePickerBR();
        bloquearDataFutura();

        aplicarCpfSomenteNumeros();
        aplicarTelefoneSomenteNumeros();
        aplicarIdSomenteNumeros();

        listarTodos();
    }

    // ============================================================
    // CPF — aceita apenas números enquanto digita
    // ============================================================
    private void aplicarCpfSomenteNumeros() {
        txtCpf.setTextFormatter(new TextFormatter<>(change -> {
            if (!change.getControlNewText().matches("\\d*")) return null;
            if (change.getControlNewText().length() > 11) return null;
            return change;
        }));
    }

    // ============================================================
    // ID — somente números
    // ============================================================
    private void aplicarIdSomenteNumeros() {
        txtId.setTextFormatter(new TextFormatter<>(change -> {
            if (!change.getControlNewText().matches("\\d*")) return null;
            return change;
        }));
    }

    // ============================================================
    // TELEFONE — somente números ao digitar
    // ============================================================
    private void aplicarTelefoneSomenteNumeros() {
        txtTelefone.setTextFormatter(new TextFormatter<>(change -> {
            if (!change.getControlNewText().matches("\\d*")) return null;
            if (change.getControlNewText().length() > 11) return null; // máximo 11 dígitos
            return change;
        }));
    }

    // ============================================================
    // FORMATA TELEFONE APENAS AO SALVAR
    // ============================================================
    private String formatarTelefone(String numero) {
        numero = numero.replaceAll("\\D", "");

        if (numero.length() == 10) {
            return String.format("(%s) %s-%s",
                    numero.substring(0, 2),
                    numero.substring(2, 6),
                    numero.substring(6));
        }

        if (numero.length() == 11) {
            return String.format("(%s) %s-%s",
                    numero.substring(0, 2),
                    numero.substring(2, 7),
                    numero.substring(7));
        }

        return numero;
    }

    // ============================================================
    // DATE PICKER BR
    // ============================================================
    private void configurarDatePickerBR() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        dateNascimento.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                return (date != null) ? date.format(formatter) : "";
            }

            @Override
            public LocalDate fromString(String s) {
                return (s == null || s.isEmpty()) ? null : LocalDate.parse(s, formatter);
            }
        });
    }

    private void bloquearDataFutura() {
        dateNascimento.setDayCellFactory(d -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);

                if (!empty && date.isAfter(LocalDate.now())) {
                    setDisable(true);
                }
            }
        });
    }

    // ============================================================
    // BOTÕES
    // ============================================================
    @FXML
    public void cadastrar() {

        lblErro.setText("");

        String nome = txtNome.getText().trim();
        String cpfNumeros = txtCpf.getText().replaceAll("\\D", "");
        LocalDate data = dateNascimento.getValue();
        String telefoneNumero = txtTelefone.getText().trim();

        if (nome.isEmpty() || cpfNumeros.length() != 11 || data == null || telefoneNumero.isEmpty()) {
            lblErro.setText("Preencha todos os campos corretamente.");
            return;
        }

        String cpf = formatarCPF(cpfNumeros);
        String telefone = formatarTelefone(telefoneNumero);
        int novoId = gerarProximoId();

        Paciente p = new Paciente(novoId, nome, cpf, data, telefone);
        dao.salvarPaciente(p);

        listarTodos();
        limparCampos();
    }

    @FXML
    public void buscar() {

        String nome = txtNome.getText().trim().toLowerCase();
        String idStr = txtId.getText().trim();

        List<Paciente> lista = dao.listarPacientes();

        List<Paciente> filtrados = lista.stream()
                .filter(p ->
                        (idStr.isEmpty() || Integer.toString(p.getId()).equals(idStr)) &&
                                (nome.isEmpty() || p.getNome().toLowerCase().contains(nome))
                )
                .collect(Collectors.toList());

        tabelaPacientes.setItems(FXCollections.observableArrayList(filtrados));
    }

    @FXML
    public void atualizar() {

        if (txtId.getText().isEmpty()) {
            lblErro.setText("Informe o ID.");
            return;
        }

        int id = Integer.parseInt(txtId.getText());

        Optional<Paciente> opt = dao.listarPacientes().stream()
                .filter(p -> p.getId() == id)
                .findFirst();

        if (opt.isEmpty()) {
            lblErro.setText("Paciente não encontrado.");
            return;
        }

        Paciente atual = opt.get();

        String cpf =
                txtCpf.getText().isEmpty()
                        ? atual.getCpf()
                        : formatarCPF(txtCpf.getText().replaceAll("\\D", ""));

        String telefone =
                txtTelefone.getText().isEmpty()
                        ? atual.getTelefone()
                        : formatarTelefone(txtTelefone.getText());

        Paciente novo = new Paciente(
                id,
                txtNome.getText().isEmpty() ? atual.getNome() : txtNome.getText(),
                cpf,
                dateNascimento.getValue() == null ? atual.getDataNascimento() : dateNascimento.getValue(),
                telefone
        );

        dao.atualizarPaciente(novo);
        listarTodos();
        limparCampos();
    }

    @FXML
    public void excluir() {

        String idStr = txtId.getText().trim();
        if (idStr.isEmpty()) {
            lblErro.setText("Informe um ID.");
            return;
        }

        int id = Integer.parseInt(idStr);
        dao.excluirPaciente(id);

        listarTodos();
        limparCampos();
    }

    @FXML
    public void voltar() {
        limparCampos();
        listarTodos();
        lblErro.setText("");
    }

    // ============================================================
    // LISTA / LIMPAR / ID
    // ============================================================
    @FXML
    public void listarTodos() {
        ObservableList<Paciente> lista = FXCollections.observableArrayList(dao.listarPacientes());
        tabelaPacientes.setItems(lista);
    }

    private void limparCampos() {
        txtId.clear();
        txtNome.clear();
        txtCpf.clear();
        dateNascimento.setValue(null);
        txtTelefone.clear();
        lblErro.setText("");
    }

    private int gerarProximoId() {
        int ultimoId = 0;

        try (BufferedReader br = new BufferedReader(new FileReader("pacientes.csv"))) {
            br.readLine();
            String linha;

            while ((linha = br.readLine()) != null) {
                if (!linha.trim().isEmpty()) {
                    int id = Integer.parseInt(linha.split(";")[0]);
                    ultimoId = Math.max(ultimoId, id);
                }
            }
        } catch (Exception ignored) {}

        return ultimoId + 1;
    }

    // ============================================================
    // CPF FORMATADO 000.000.000-00
    // ============================================================
    private String formatarCPF(String cpfNumeros) {
        if (cpfNumeros == null || cpfNumeros.length() != 11)
            return cpfNumeros;

        return cpfNumeros.substring(0,3) + "." +
                cpfNumeros.substring(3,6) + "." +
                cpfNumeros.substring(6,9) + "-" +
                cpfNumeros.substring(9);
    }
}
