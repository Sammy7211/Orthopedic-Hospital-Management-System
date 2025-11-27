package orthopedic;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main application class to launch the OHMS JavaFX interface.
 */
public class OHMS_App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Load the FXML file and set the controller
        FXMLLoader loader = new FXMLLoader(getClass().getResource("OHMS_GUI.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);

        stage.setTitle("Orthopedic Hospital Management POC");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        // Launch the JavaFX application
        launch(args);
    }
}