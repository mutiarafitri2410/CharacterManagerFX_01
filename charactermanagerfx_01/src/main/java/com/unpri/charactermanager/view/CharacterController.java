package com.unpri.charactermanager.view;

import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class CharacterController {

    @FXML
    private Label countLabel;

    @FXML
    private TextField nameField;

    @FXML
    private ComboBox<CharacterType> typeCombo;

    @FXML
    private Spinner<Integer> levelSpinner;

    @FXML
    private Label messageLabel;

    @FXML
    private VBox cardsBox;

    @FXML
    private Label statusLabel;

    @FXML
    private Label averageLabel;

    private CharacterManager manager;

    @FXML
    public void initialize() {

        typeCombo.getItems().setAll(CharacterType.values());

        levelSpinner.setValueFactory(
            new SpinnerValueFactory.IntegerSpinnerValueFactory(
                1, 99, 1
            )
        );

        statusLabel.setText("Ready");
    }

    public void setManager(CharacterManager manager) {
        this.manager = manager;
        refreshList();
    }

    @FXML
    private void handleSave() {

        if (manager == null) {
            messageLabel.setText("Manager belum tersedia");
            return;
        }

        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            messageLabel.setText("Nama wajib diisi");
            return;
        }

        if (name.length() < 3 || name.length() > 20) {
            messageLabel.setText("Nama harus 3-20 karakter");
            return;
        }

        if (!name.matches("[A-Za-z ]+")) {
            messageLabel.setText("Nama hanya huruf dan spasi");
            return;
        }

        if (manager.isNameTaken(name)) {
            messageLabel.setText("Nama sudah dipakai");
            return;
        }

        CharacterType type = typeCombo.getValue();

        if (type == null) {
            messageLabel.setText("Tipe karakter wajib dipilih");
            return;
        }

        try {
            int level = Integer.parseInt(
                levelSpinner.getEditor().getText().trim()
            );

            if (level < 1 || level > 99) {
                messageLabel.setText("Level harus 1-99");
                return;
            }

            Character character = new Character(name, type, level);

            boolean success = manager.addCharacter(character);

            if (success) {
                messageLabel.setText("Karakter berhasil ditambahkan");
                statusLabel.setText("Tersimpan: " + name);

                resetForm();
                refreshList();

            } else {
                messageLabel.setText("Nama sudah dipakai");
            }

        } catch (NumberFormatException e) {
            messageLabel.setText("Level harus berupa angka");

        } catch (IllegalArgumentException e) {
            messageLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleReset() {
        resetForm();
        messageLabel.setText("");
        statusLabel.setText("Form berhasil direset");
    }

    private void resetForm() {

        nameField.clear();

        typeCombo.getSelectionModel().clearSelection();

        levelSpinner.getValueFactory().setValue(1);
    }

    private void refreshList() {

        if (manager == null) {
            return;
        }

        cardsBox.getChildren().clear();

        for (Character character : manager.getAllCharacters()) {

            Label card = new Label(
                character.getName()
                + " | " + character.getType()
                + " | Level " + character.getLevel()
            );

            card.setMaxWidth(Double.MAX_VALUE);

            card.setStyle(
                "-fx-background-color: white;"
                + "-fx-padding: 15;"
                + "-fx-background-radius: 10;"
                + "-fx-font-size: 14px;"
            );

            cardsBox.getChildren().add(card);
        }

        countLabel.setText(
            manager.getTotalCharacters() + " Characters"
        );

        averageLabel.setText(
            String.format("%.1f", manager.getAverageLevel())
        );
    }
}