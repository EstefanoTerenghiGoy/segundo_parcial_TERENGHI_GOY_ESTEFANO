package modelo;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class GestorArchivoTicket {
    public void escribirTicket(List<ItemCarrito> itemsCarrito, double totalFinal){
        File archivoContador = new File("ticket.txt");
        BufferedWriter bw = null;
        
        try {
            FileWriter fw = new FileWriter(archivoContador);
            bw = new BufferedWriter(fw);
            if (itemsCarrito == null) {
                return; 
            }
            
            bw.write("Nombre producto  -  Cantidad  -  Subtotal");
            
            for (ItemCarrito item : itemsCarrito){
                bw.newLine();
                bw.write(item.getProducto().getNombre());
                bw.write("  -  ");
                bw.write(String.valueOf(item.getCantidad()));
                bw.write("  -  ");
                bw.write(String.valueOf(item.calcularSubTotal()));
            }
            bw.newLine();
            bw.write("TOTAL A PAGAR: $" + String.valueOf(totalFinal));
            
        } catch (IOException e) {
            System.out.println(e.getMessage());
        } finally {
            try {
                if (bw != null) bw.close();
            } catch (IOException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }
}
