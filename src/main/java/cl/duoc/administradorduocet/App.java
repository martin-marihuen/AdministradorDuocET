package cl.duoc.administradorduocet;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/administradorduocet/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 840, 540);
        stage.setTitle("Administrador Duoc ET");
        stage.setScene(scene);
        stage.show();
    }
}