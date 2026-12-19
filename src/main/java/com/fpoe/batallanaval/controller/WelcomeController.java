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
        try {
            GameFacade saved = com.fpoe.batallanaval.persistence.GameStorage.load();
            if (saved != null) {
                continueButton.setDisable(false);
                continueButton.setOnAction(event -> resume(saved));
            }
        } catch (IOException ex) {
            messageLabel.setText("No se pudo leer la partida: " + ex.getMessage());
        }
    }

    /**
     * Abre la batalla sin generar otra flota.
     * @param saved partida activa recuperada del disco
     */
    private void resume(GameFacade saved) {
        try {
            var url = getClass().getResource("/com/fpoe/batallanaval/game-view.fxml");
            if (url == null) throw new IOException("Falta game-view.fxml");
            FXMLLoader loader = new FXMLLoader(url);
            Parent root = loader.load();
            GameController controller = loader.getController();
            if (controller == null) throw new IOException("Falta GameController");
            controller.initGame(saved);
            var scene = nicknameField.getScene();
            scene.setRoot(root);
            scene.getWindow().sizeToScene();
        } catch (IOException ex) {
            messageLabel.setText("No se pudo continuar: " + ex.getMessage());
        }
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