package com.fpoe.batallanaval.controller;

import com.fpoe.batallanaval.facade.GameFacade;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import java.io.IOException;

/** Gestiona la pantalla de inicio de Batalla Naval. */
public class WelcomeController {

    @FXML private TextField nicknameField;
    @FXML private Button newGameButton;
    @FXML private Button continueButton;
    @FXML private Label messageLabel;

    /** Conecta los eventos al cargar la vista. */
    @FXML
    private void initialize() {
        newGameButton.setOnAction(event -> newGame());
        nicknameField.setOnAction(event -> newGame());
        continueButton.setDisable(true);
    }

    /** Valida el nombre y abre la vista de colocacion. */
    private void newGame() {

        String name = nicknameField.getText().strip();

        if (name.isEmpty()) {
            messageLabel.setText("Escribe tu nickname para comenzar.");
            return;
        }

        try {
            GameFacade game = new GameFacade(name);

            var url = getClass().getResource(
                "/com/fpoe/batallanaval/placement-view.fxml"
            );

            if (url == null) {
                throw new IOException("No se encontro placement-view.fxml");
            }

            FXMLLoader loader = new FXMLLoader(url);
            Parent root = loader.load();

            Label player = (Label) loader.getNamespace().get("playerLabel");

            player.setText("Capitán: " + game.getNickname());

            PlacementController controller = loader.getController();
            controller.initGame(game);
            nicknameField.getScene().setRoot(root);

        } catch (IOException | IllegalArgumentException ex) {
            messageLabel.setText("No se pudo iniciar: " + ex.getMessage());
        }
    }
}