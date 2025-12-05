package org.controller;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.dao.DespesaDAO;
import org.model.Despesa;

import java.time.LocalDate;

public class TelaDespesasController {

    @FXML private TextField txtDescricao;
    @FXML private TextField txtValor;
    @FXML private DatePicker dateData;
    @FXML private ComboBox<String> cbCategoria;

    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;

    @FXML private TableView<Despesa> tabela;

    @FXML private TableColumn<Despesa, Integer> colId;
    @FXML private TableColumn<Despesa, String> colDesc;
    @FXML private TableColumn<Despesa, Double> colValor;
    @FXML private TableColumn<Despesa, LocalDate> colData;
    @FXML private TableColumn<Despesa, String> colCat;

    @FXML private Label lblTotal;

    private final DespesaDAO dao = new DespesaDAO();
    private ObservableList<Despesa> listaObs;

    @FXML
    private void initialize() {

        // Carregar categorias
        cbCategoria.getItems().addAll("Alimentação", "Transporte", "Lazer", "Saúde");

        // Configurar colunas
        colId.setCellValueFactory(f -> new SimpleIntegerProperty(f.getValue().getId()).asObject());
        colDesc.setCellValueFactory(f -> new SimpleStringProperty(f.getValue().getDescricao()));
        colValor.setCellValueFactory(f -> new SimpleDoubleProperty(f.getValue().getValor()).asObject());
        colData.setCellValueFactory(f -> new SimpleObjectProperty<>(f.getValue().getData()));
        colCat.setCellValueFactory(f -> new SimpleStringProperty(f.getValue().getCategoria()));

        // Tabela
        listaObs = FXCollections.observableArrayList(dao.listarDespesas());
        tabela.setItems(listaObs);

        atualizarTotal();

        // Botões
        btnAdd.setOnAction(e -> adicionar());
        btnUpdate.setOnAction(e -> atualizar());
        btnDelete.setOnAction(e -> excluir());

        // Quando clicar na tabela
        tabela.setOnMouseClicked(e -> preencherCampos());
    }

    private void adicionar() {
        try {
            if (txtDescricao.getText().isEmpty() ||
                    txtValor.getText().isEmpty() ||
                    dateData.getValue() == null ||
                    cbCategoria.getValue() == null) {

                erro("Preencha todos os campos!");
                return;
            }

            Despesa d = new Despesa(
                    0,
                    txtDescricao.getText(),
                    Double.parseDouble(txtValor.getText()),
                    dateData.getValue(),
                    cbCategoria.getValue()
            );

            dao.salvarDespesa(d);
            recarregarTabela();

        } catch (Exception ex) {
            erro("Erro ao adicionar: " + ex.getMessage());
        }
    }

    private void atualizar() {
        Despesa selecionada = tabela.getSelectionModel().getSelectedItem();

        if (selecionada == null) {
            erro("Selecione uma despesa.");
            return;
        }

        try {
            Despesa nova = new Despesa(
                    selecionada.getId(),
                    txtDescricao.getText(),
                    Double.parseDouble(txtValor.getText()),
                    dateData.getValue(),
                    cbCategoria.getValue()
            );

            dao.atualizarDespesa(nova);
            recarregarTabela();

        } catch (Exception ex) {
            erro("Erro ao atualizar: " + ex.getMessage());
        }
    }

    private void excluir() {
        Despesa selecionada = tabela.getSelectionModel().getSelectedItem();

        if (selecionada == null) {
            erro("Selecione uma despesa.");
            return;
        }

        dao.excluirDespesa(selecionada.getId());
        recarregarTabela();
    }

    private void preencherCampos() {
        Despesa d = tabela.getSelectionModel().getSelectedItem();
        if (d != null) {
            txtDescricao.setText(d.getDescricao());
            txtValor.setText(String.valueOf(d.getValor()));
            dateData.setValue(d.getData());
            cbCategoria.setValue(d.getCategoria());
        }
    }

    private void recarregarTabela() {
        listaObs.setAll(dao.listarDespesas());
        atualizarTotal();
        limparCampos();
    }

    private void atualizarTotal() {
        lblTotal.setText("R$ " + dao.calcularTotalDespesas());
    }

    private void limparCampos() {
        txtDescricao.clear();
        txtValor.clear();
        dateData.setValue(null);
        cbCategoria.setValue(null);
    }

    private void erro(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg);
        a.show();
    }
}
