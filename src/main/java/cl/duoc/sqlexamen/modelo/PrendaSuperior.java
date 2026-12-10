package cl.duoc.sqlexamen.modelo;

import cl.duoc.sqlexamen.excepciones.ValidacionException;
import java.util.List;

public class PrendaSuperior extends PrendaImportada {
    public static final List<String> CORTES_VALIDOS = List.of("Oversize", "Boxy Fit", "Regular");

    private double anchoPechoCm;
    private String tipoCorte;

    public PrendaSuperior(String codigo, String nombreModelo, String tallaOrigen, int precioBase, String estado,
                          Proveedor proveedor, double anchoPechoCm, String tipoCorte) throws ValidacionException {
        super(codigo, nombreModelo, tallaOrigen, precioBase, estado, proveedor);
        setAnchoPechoCm(anchoPechoCm);
        setTipoCorte(tipoCorte);
    }

    @Override
    public int calcularPrecioFinal() {
        int recargo = (tipoCorte.equals("Oversize") || tipoCorte.equals("Boxy Fit")) ? 4000 : 2000;
        return getPrecioBase() + recargo;
    }

    @Override
    public String calcularTallaChilena() {
        if (anchoPechoCm < 48.0) return "XS";
        if (anchoPechoCm < 53.0) return "S";
        if (anchoPechoCm < 58.0) return "M";
        if (anchoPechoCm < 63.0) return "L";
        return "XL";
    }

    @Override
    public String getTipoPrenda() {
        return "PrendaSuperior";
    }

    public double getAnchoPechoCm() { return anchoPechoCm; }
    public void setAnchoPechoCm(double anchoPechoCm) throws ValidacionException {
        if (anchoPechoCm < 40.0 || anchoPechoCm > 80.0) {
            throw new ValidacionException("El ancho de pecho debe estar entre 40.0 y 80.0 cm.");
        }
        this.anchoPechoCm = anchoPechoCm;
    }

    public String getTipoCorte() { return tipoCorte; }
    public void setTipoCorte(String tipoCorte) throws ValidacionException {
        if (tipoCorte == null || !CORTES_VALIDOS.contains(tipoCorte)) {
            throw new ValidacionException("El tipo de corte debe ser Oversize, Boxy Fit o Regular.");
        }
        this.tipoCorte = tipoCorte;
    }
}