package cl.duoc.sqlexamen.modelo;

import cl.duoc.sqlexamen.excepciones.ValidacionException;
import java.util.List;

public class Proveedor {
    public static final List<String> PAISES_VALIDOS = List.of("China", "Corea del Sur", "Japón", "EE.UU.");

    private int idProveedor;
    private String idFiscal;
    private String nombreMarca;
    private String paisOrigen;

    public Proveedor(int idProveedor, String idFiscal, String nombreMarca, String paisOrigen) throws ValidacionException {
        setIdProveedor(idProveedor);
        setIdFiscal(idFiscal);
        setNombreMarca(nombreMarca);
        setPaisOrigen(paisOrigen);
    }

    public int getIdProveedor() { return idProveedor; }
    public void setIdProveedor(int idProveedor) { this.idProveedor = idProveedor; }

    public String getIdFiscal() { return idFiscal; }
    public void setIdFiscal(String idFiscal) throws ValidacionException {
        if (idFiscal == null || idFiscal.trim().length() < 6 || idFiscal.trim().length() > 15) {
            throw new ValidacionException("El ID Fiscal debe tener entre 6 y 15 caracteres.");
        }
        this.idFiscal = idFiscal.trim().toUpperCase();
    }

    public String getNombreMarca() { return nombreMarca; }
    public void setNombreMarca(String nombreMarca) throws ValidacionException {
        if (nombreMarca == null || nombreMarca.trim().length() < 2 || nombreMarca.trim().length() > 50) {
            throw new ValidacionException("El nombre de la marca debe tener entre 2 y 50 caracteres.");
        }
        this.nombreMarca = nombreMarca.trim();
    }

    public String getPaisOrigen() { return paisOrigen; }
    public void setPaisOrigen(String paisOrigen) throws ValidacionException {
        if (paisOrigen == null || !PAISES_VALIDOS.contains(paisOrigen.trim())) {
            throw new ValidacionException("País inválido. Opciones permitidas: " + PAISES_VALIDOS);
        }
        this.paisOrigen = paisOrigen.trim();
    }

    @Override
    public String toString() {
        return nombreMarca + " (" + paisOrigen + ")";
    }
}