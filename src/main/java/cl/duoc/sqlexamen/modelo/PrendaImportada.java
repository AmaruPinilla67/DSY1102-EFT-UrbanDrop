package cl.duoc.sqlexamen.modelo;

import cl.duoc.sqlexamen.excepciones.ValidacionException;
import java.util.List;

public abstract class PrendaImportada implements ConvertibleTallaje {
    public static final List<String> ESTADOS_VALIDOS = List.of(
            "En tránsito",
            "En revisión de tallaje",
            "Disponible en tienda",
            "Vendida"
    );

    public static final List<String> TALLAS_ORIGEN_VALIDAS = List.of("S", "M", "L", "XL", "XXL");

    private String codigo;
    private String nombreModelo;
    private String tallaOrigen;
    private int precioBase;
    private String estado;
    private Proveedor proveedor;

    public PrendaImportada(String codigo, String nombreModelo, String tallaOrigen, int precioBase, String estado, Proveedor proveedor) throws ValidacionException {
        setCodigo(codigo);
        setNombreModelo(nombreModelo);
        setTallaOrigen(tallaOrigen);
        setPrecioBase(precioBase);
        setEstado(estado == null ? "En tránsito" : estado);
        setProveedor(proveedor);
    }

    public abstract int calcularPrecioFinal();

    public abstract String getTipoPrenda();

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.trim().matches("^STR-\\d{4}$")) {
            throw new ValidacionException("El código debe tener el formato exacto STR-XXXX (ej: STR-0001).");
        }
        this.codigo = codigo.trim();
    }

    public String getNombreModelo() { return nombreModelo; }
    public void setNombreModelo(String nombreModelo) throws ValidacionException {
        if (nombreModelo == null || nombreModelo.trim().length() < 3 || nombreModelo.trim().length() > 60) {
            throw new ValidacionException("El nombre del modelo debe tener entre 3 y 60 caracteres.");
        }
        this.nombreModelo = nombreModelo.trim();
    }

    public String getTallaOrigen() { return tallaOrigen; }
    public void setTallaOrigen(String tallaOrigen) throws ValidacionException {
        if (tallaOrigen == null || !TALLAS_ORIGEN_VALIDAS.contains(tallaOrigen)) {
            throw new ValidacionException("La talla de origen debe ser S, M, L, XL o XXL.");
        }
        this.tallaOrigen = tallaOrigen;
    }

    public int getPrecioBase() { return precioBase; }
    public void setPrecioBase(int precioBase) throws ValidacionException {
        if (precioBase < 5000 || precioBase > 250000) {
            throw new ValidacionException("El precio base debe estar entre $5.000 y $250.000 CLP.");
        }
        this.precioBase = precioBase;
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) throws ValidacionException {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
            throw new ValidacionException("Estado inválido. Valores permitidos: " + ESTADOS_VALIDOS);
        }
        this.estado = estado;
    }

    public Proveedor getProveedor() { return proveedor; }
    public void setProveedor(Proveedor proveedor) throws ValidacionException {
        if (proveedor == null) {
            throw new ValidacionException("Debe asociar un proveedor válido a la prenda.");
        }
        this.proveedor = proveedor;
    }
}