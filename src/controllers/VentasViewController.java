package controllers;

import exceptions.CantidadMenorAUnoException;
import exceptions.CantidadVaciaException;
import exceptions.CarritoVacioException;
import exceptions.ProductoNoSeleccionadoException;
import exceptions.StockInsuficienteException;
import java.io.FileNotFoundException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import modelo.GestorArchivoTicket;
import modelo.ItemCarrito;
import modelo.Producto;


public class VentasViewController implements Initializable {

    List<Producto> productosLista = new ArrayList<>();
    List<ItemCarrito> items = new ArrayList();
    GestorArchivoTicket gestorTicket = new GestorArchivoTicket();
    
    @FXML
    private Button btnAgregar;
    @FXML
    private Button btnConfirmar;
    
    @FXML
    private TextField tbCantidad;
    
    @FXML
    private ListView<ItemCarrito> lvCarrito;
    
    @FXML
    private TableView<Producto> tbvProductos;
    
    @FXML
    private TableColumn<Producto, String> colNombre;
    @FXML
    private TableColumn<Producto, Double> colPrecio;
    @FXML
    private TableColumn<Producto, Integer> colStock;

    
    @FXML
    private void agregar(ActionEvent e){
        Producto productoSeleccionado = tbvProductos.getSelectionModel().getSelectedItem();
        try {
            if (productoSeleccionado == null) {
                throw new ProductoNoSeleccionadoException("Producto no seleccionado");
            }
            if (tbCantidad.getText().isEmpty()) {
                throw new CantidadVaciaException("Campo de cantidad vacío");
            }
            int cantidad = Integer.parseInt(tbCantidad.getText());
            if (cantidad <= 0) {
                throw new CantidadMenorAUnoException("Cantidad menor a 1");
            }
            
            
            String nombre = productoSeleccionado.getNombre();
            Double precio = productoSeleccionado.getPrecio();
            int stock = productoSeleccionado.getStock();

            boolean encontrado = false;

            for (ItemCarrito item : items){
                    if (item.getProducto().getNombre().equals(productoSeleccionado.getNombre())) {
                        if (cantidad > stock) {
                            throw new StockInsuficienteException("Stock insuficiente");
                        }
                        
                        item.setCantidad(item.getCantidad() + cantidad);
                        encontrado = true;
                        break; 
                    }
                }

            if (!encontrado) {
                if (cantidad > stock) {
                    throw new StockInsuficienteException("Stock insuficiente");
                }
                ItemCarrito nuevoItem = new ItemCarrito(productoSeleccionado, cantidad);
                items.add(nuevoItem);
            }

            productoSeleccionado.disminuirStock(cantidad);
            tbvProductos.refresh();

            lvCarrito.getItems().setAll(items);

            tbCantidad.clear();
        } catch (ProductoNoSeleccionadoException ex) {
            ControllerUtils.mostrarAlerta(Alert.AlertType.ERROR, "Error!", "Producto no seleccionado", "Seleccione un producto para agregar");
        } catch (CantidadVaciaException ex){
            ControllerUtils.mostrarAlerta(Alert.AlertType.ERROR, "Error!", "Cantidad no especificada", "Indique una cantidad válida");
        } catch (CantidadMenorAUnoException ex){
            ControllerUtils.mostrarAlerta(Alert.AlertType.ERROR, "Error!", "Cantidad inválida", "La cantidad debe ser mayor a 0");
        } catch (StockInsuficienteException ex){
            ControllerUtils.mostrarAlerta(Alert.AlertType.ERROR, "Error!", "Stock insuficiente", "Indique una cantidad menor o igual al stock disponible");
        }
        
            
    }   
    @FXML
    private void confirmar(ActionEvent e){
        try {
            if (items.isEmpty()) {
                throw new CarritoVacioException("El carrito está vacio");
            }

            gestorTicket.escribirTicket(items, calcularTotal());
            ControllerUtils.mostrarAlerta(Alert.AlertType.INFORMATION, "Confirmado", "Compra realizada", "Se generará un ticket con los datos de su carrito");
            ControllerUtils.serializarDatos("productos.dat", productosLista);
        } catch (CarritoVacioException ex) {
            ControllerUtils.mostrarAlerta(Alert.AlertType.ERROR, "Error!", "El carrito está vacío", "Agregue algun producto para reservar");
        }
        
    }
    
    private double calcularTotal(){
        if (items == null) {
            return 0;
        }
        
        double total = 0;
        for (ItemCarrito item : items){
            total += item.calcularSubTotal();
        }
        return total;
    }
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
            colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
            colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

            List<Producto> productosLeidos = ControllerUtils.deserializarDatos("productos.dat");
            if (productosLeidos != null) {
                productosLista = new ArrayList<>(productosLeidos);
                tbvProductos.getItems().setAll(productosLista);
                tbvProductos.refresh();
            } else {
                throw new FileNotFoundException();
            }
        } catch (FileNotFoundException e){
            ControllerUtils.mostrarAlerta(Alert.AlertType.ERROR, "Error!", "Archivo no encontrado", e.getMessage());
        } catch (Exception e) {
            ControllerUtils.mostrarAlerta(Alert.AlertType.ERROR, "Error!", "Ha ocurrido el siguiente error:", e.getMessage());
        }    
    }   
}
