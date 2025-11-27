
package controllers;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.Alert;
import javafx.scene.control.TableView;

public class ControllerUtils {
    public static void mostrarAlerta(Alert.AlertType tipoAlerta, String titulo, String headerText, String contentText){
        Alert alert = new Alert(tipoAlerta);
        alert.setTitle(titulo);
        alert.setHeaderText(headerText);
        alert.setContentText(contentText);
        alert.showAndWait();
    }
    
    public static <T extends Serializable> void serializarDatos(String rutaArchivo, List<T> listaAGuardar){
        ObjectOutputStream oos = null;
        try {
            FileOutputStream fos = new FileOutputStream(rutaArchivo);
            oos = new ObjectOutputStream(fos);
            
            oos.writeObject(listaAGuardar);
            
        } catch (IOException e) {
            System.out.println(e.getMessage());
        } finally {
            try {
                if (oos != null) oos.close();
            } catch (IOException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }
    
    
    public static <T extends Serializable> List<T> deserializarDatos(String rutaArchivo){
        List<T> lista = new ArrayList<>();
        ObjectInputStream ois = null;
        try {
            FileInputStream fis = new FileInputStream(rutaArchivo);
            ois = new ObjectInputStream(fis);
            
            lista = (List<T>) ois.readObject();
        } catch (FileNotFoundException e){
            System.out.println(e.getMessage());
        } catch (IOException | ClassNotFoundException e) {
            System.out.println(e);
        } finally {
            try {
                if (ois != null) ois.close();
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
        return lista;
    }
    
    
    public static <T> void actualizarTableView(TableView<T> tableView, List<T> lista){
        tableView.getItems().setAll(lista);
    }
    
}
