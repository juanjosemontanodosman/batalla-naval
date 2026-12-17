package com.fpoe.batallanaval;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Clase principal de la Batalla Naval: abre la pantalla de inicio.
 */
public class HelloApplication extends Application {

    /** Nombre del FXML de la pantalla de inicio. */
    private static final String WELCOME_VIEW = "welcome-view.fxml";

    /**
     * Carga la pantalla de inicio y la muestra en la ventana.
     * <p>Cargar un FXML puede lanzar IOException, que es una excepcion marcada:
     * Java obliga a atraparla o declararla. Aqui se atrapa con try-catch y se
     * muestra un mensaje de error en vez de que el programa se cierre.</p>
     *
     * @param stage ventana principal que crea JavaFX
     */
    @Override
    public void start(Stage stage) {
        try {
            URL location = HelloApplication.class.getResource(WELCOME_VIEW);
            if (location == null) {
                throw new IOException("No se encontró el archivo " + WELCOME_VIEW);
            }
            FXMLLoader loader = new FXMLLoader(location);
            Scene scene = new Scene(loader.load());
            stage.setTitle("Batalla Naval");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No se pudo abrir el juego");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}