package cl.duoc.rentadeequipos.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ArriendoController {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}
