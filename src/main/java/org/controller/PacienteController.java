package org.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import org.dao.PacienteDAO;
import org.model.Paciente;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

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

    private final PacienteDAO dao = new PacienteDAO();

    @FXML
    public void initialize() {

        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colCpf.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCpf()));

        DateTimeFormatter formatBR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        colNascimento.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDataNascimento()));
        colNascimento.setCellFactory(column -> new TableCell<>() {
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

    // ----------- FILTROS DE ENTRADA -----------
    private void aplicarCpfSomenteNumeros() {
        txtCpf.setTextFormatter(new TextFormatter<>(change -> {
            if (!change.getControlNewText().matches("\\d*")) return null;
            if (change.getControlNewText().length() > 11) return null;
            return change;
        }));
    }

    private void aplicarIdSomenteNumeros() {
        txtId.setTextFormatter(new TextFormatter<>(change -> {
            if (!change.getControlNewText().matches("\\d*")) return null;
            return change;
        }));
    }

    private void aplicarTelefoneSomenteNumeros() {
        txtTelefone.setTextFormatter(new TextFormatter<>(change -> {
            if (!change.getControlNewText().matches("\\d*")) return null;
            if (change.getControlNewText().length() > 11) return null;
            return change;
        }));
    }

    // ----------- TELEFONE FORMATADO -----------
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

    // ----------- DATE PICKER BR -----------
    private void configurarDatePickerBR() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        dateNascimento.setConverter(new StringConverter<>() {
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
                setDisable(!empty && date.isAfter(LocalDate.now()));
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

        Paciente p = new Paciente();
        p.setNome(nome);
        p.setCpf(formatarCPF(cpfNumeros));
        p.setDataNascimento(data);
        p.setTelefone(formatarTelefone(telefoneNumero));

        dao.salvarPaciente(p);   // ID agora é gerado automaticamente pelo banco

        listarTodos();
        limparCampos();
    }

    @FXML
    public void buscar() {

        String nome = txtNome.getText().trim();
        String idStr = txtId.getText().trim();

        if (!idStr.isEmpty()) {
            int id = Integer.parseInt(idStr);
            Paciente p = dao.buscarPorId(id);

            if (p != null) {
                tabelaPacientes.setItems(FXCollections.observableArrayList(p));
            } else {
                tabelaPacientes.setItems(FXCollections.observableArrayList());
                lblErro.setText("Paciente não encontrado.");
            }
            return;
        }

        if (!nome.isEmpty()) {
            tabelaPacientes.setItems(FXCollections.observableArrayList(
                    dao.buscarPacientePorNome(nome)
            ));
            return;
        }

        listarTodos();
    }

    @FXML
    public void atualizar() {

        if (txtId.getText().isEmpty()) {
            lblErro.setText("Informe o ID.");
            return;
        }

        int id = Integer.parseInt(txtId.getText());

        Paciente atual = dao.buscarPorId(id);
        if (atual == null) {
            lblErro.setText("Paciente não encontrado.");
            return;
        }

        // Atualiza apenas os campos preenchidos
        if (!txtNome.getText().isEmpty()) atual.setNome(txtNome.getText());
        if (!txtCpf.getText().isEmpty()) atual.setCpf(formatarCPF(txtCpf.getText().replaceAll("\\D", "")));
        if (dateNascimento.getValue() != null) atual.setDataNascimento(dateNascimento.getValue());
        if (!txtTelefone.getText().isEmpty()) atual.setTelefone(formatarTelefone(txtTelefone.getText()));

        dao.atualizarPaciente(atual);

        listarTodos();
        limparCampos();
    }

    @FXML
    public void excluir() {

        if (txtId.getText().isEmpty()) {
            lblErro.setText("Informe o ID.");
            return;
        }

        int id = Integer.parseInt(txtId.getText());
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

    // ----------- LISTAR / LIMPAR -----------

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

    // ----------- CPF FORMATADO -----------
    private String formatarCPF(String cpfNumeros) {
        if (cpfNumeros.length() != 11) return cpfNumeros;

        return cpfNumeros.substring(0,3) + "." +
                cpfNumeros.substring(3,6) + "." +
                cpfNumeros.substring(6,9) + "-" +
                cpfNumeros.substring(9);
    }
}
