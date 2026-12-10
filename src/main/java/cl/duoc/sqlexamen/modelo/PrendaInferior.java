package cl.duoc.sqlexamen.modelo;

import cl.duoc.sqlexamen.excepciones.ValidacionException;

public class PrendaInferior extends PrendaImportada {
    private double cinturaCm;
    private double largoPiernaCm;

    public PrendaInferior(String codigo, String nombreModelo, String tallaOrigen, int precioBase, String estado,
                          Proveedor proveedor, double cinturaCm, double largoPiernaCm) throws ValidacionException {
        super(codigo, nombreModelo, tallaOrigen, precioBase, estado, proveedor);
        setCinturaCm(cinturaCm);
        setLargoPiernaCm(largoPiernaCm);
    }

    @Override
    public int calcularPrecioFinal() {
        int recargo = (largoPiernaCm > 105.0) ? 5000 : 3000;
        return getPrecioBase() + recargo;
    }

    @Override
    public String calcularTallaChilena() {
        if (cinturaCm < 72.0) return "XS";
        if (cinturaCm < 78.0) return "S";
        if (cinturaCm < 84.0) return "M";
        if (cinturaCm < 92.0) return "L";
        return "XL";
    }

    @Override
    public String getTipoPrenda() {
        return "PrendaInferior";
    }

    public double getCinturaCm() { return cinturaCm; }
    public void setCinturaCm(double cinturaCm) throws ValidacionException {
        if (cinturaCm < 60.0 || cinturaCm > 120.0) {
            throw new ValidacionException("La medida de cintura debe estar entre 60.0 y 120.0 cm.");
        }
        this.cinturaCm = cinturaCm;
    }

    public double getLargoPiernaCm() { return largoPiernaCm; }
    public void setLargoPiernaCm(double largoPiernaCm) throws ValidacionException {
        if (largoPiernaCm < 40.0 || largoPiernaCm > 120.0) {
            throw new ValidacionException("El largo de pierna debe estar entre 40.0 y 120.0 cm.");
        }
        this.largoPiernaCm = largoPiernaCm;
    }
}