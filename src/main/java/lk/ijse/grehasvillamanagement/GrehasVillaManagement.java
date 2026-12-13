package lk.ijse.grehasvillamanagement;

import java.io.IOException;
import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class GrehasVillaManagement extends Application {

   private static Scene scene;
    
    @Override
    public void start(Stage stage) throws Exception{
        scene = new Scene(loadFxml("Login"),1000,600);
        stage.setScene(scene);
        stage.show();
        
    }
    public static Parent loadFxml(String fxml)throws IOException{
      FXMLLoader fxmlLoader = new FXMLLoader(GrehasVillaManagement.class.getResource("/views/"+ fxml + ".fxml")); 
      return fxmlLoader.load();
    }
    public static void main(String[] args) {
        launch();
    }
}
