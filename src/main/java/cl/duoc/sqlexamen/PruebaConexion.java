package cl.duoc.sqlexamen;

import cl.duoc.sqlexamen.modelo.PrendaImportada;
import cl.duoc.sqlexamen.modelo.Proveedor;
import cl.duoc.sqlexamen.servicio.PrendaServicio;

import java.util.List;

public class PruebaConexion {
    public static void main(String[] args) {
        System.out.println("=== INICIANDO PRUEBA DE CONEXIÓN A URBANDROP_DB ===");
        PrendaServicio servicio = new PrendaServicio();

        try {
            // 1. Probar lectura de proveedores
            List<Proveedor> proveedores = servicio.obtenerProveedores();
            System.out.println("\nProveedores cargados desde MySQL: " + proveedores.size());
            for (Proveedor p : proveedores) {
                System.out.println(" - " + p);
            }

            // 2. Probar lectura de prendas + polimorfismo + conversión de tallaje
            List<PrendaImportada> inventario = servicio.obtenerInventario();
            System.out.println("\nPrendas cargadas desde MySQL: " + inventario.size());
            for (PrendaImportada prenda : inventario) {
                System.out.printf(" - [%s] %s (%s) | Origen: %s -> Chile: %s | Precio Final: $%d | Estado: %s%n",
                        prenda.getCodigo(),
                        prenda.getNombreModelo(),
                        prenda.getTipoPrenda(),
                        prenda.getTallaOrigen(),
                        prenda.calcularTallaChilena(),
                        prenda.calcularPrecioFinal(),
                        prenda.getEstado()
                );
            }

            System.out.println("\n¡ÉXITO TOTAL! Conexión JDBC, Modelo POO y Capa de Servicio funcionando.");

        } catch (Exception e) {
            System.err.println("\nERROR EN LA PRUEBA: " + e.getMessage());
            e.printStackTrace();
        }
    }
}