package cl.duoc.sqlexamen.servicio;

import cl.duoc.sqlexamen.dao.PrendaImportadaDAO;
import cl.duoc.sqlexamen.dao.ProveedorDAO;
import cl.duoc.sqlexamen.excepciones.PersistenciaException;
import cl.duoc.sqlexamen.excepciones.ValidacionException;
import cl.duoc.sqlexamen.modelo.PrendaImportada;
import cl.duoc.sqlexamen.modelo.Proveedor;

import java.util.List;

public class PrendaServicio {
    private final PrendaImportadaDAO prendaDAO;
    private final ProveedorDAO proveedorDAO;

    public PrendaServicio() {
        this.prendaDAO = new PrendaImportadaDAO();
        this.proveedorDAO = new ProveedorDAO();
    }

    public List<PrendaImportada> obtenerInventario() throws PersistenciaException {
        return prendaDAO.listarTodas();
    }

    public List<Proveedor> obtenerProveedores() throws PersistenciaException {
        return proveedorDAO.listarTodos();
    }

    public void registrarProveedor(Proveedor proveedor) throws PersistenciaException, ValidacionException {
        if (proveedor == null) {
            throw new ValidacionException("Los datos del proveedor no pueden estar vacíos.");
        }
        proveedorDAO.insertar(proveedor);
    }

    public void registrarPrenda(PrendaImportada prenda) throws PersistenciaException, ValidacionException {
        if (prenda == null) {
            throw new ValidacionException("La prenda no puede ser nula.");
        }
        if (prendaDAO.existeCodigo(prenda.getCodigo())) {
            throw new ValidacionException("Ya existe una prenda registrada con el código " + prenda.getCodigo() + ".");
        }
        // TODO: Enchufar aquí regla de negocio adicional si el docente asigna variante R de creación
        prendaDAO.insertar(prenda);
    }

    public void actualizarPrenda(PrendaImportada prenda) throws PersistenciaException, ValidacionException {
        if (prenda == null) {
            throw new ValidacionException("Debe seleccionar una prenda válida para actualizar.");
        }
        if (!prendaDAO.existeCodigo(prenda.getCodigo())) {
            throw new ValidacionException("No se encontró la prenda con código " + prenda.getCodigo() + ".");
        }
        // TODO: Enchufar aquí regla de negocio de transición de estado o edición según variante R
        prendaDAO.actualizar(prenda);
    }

    public void eliminarPrenda(PrendaImportada prenda) throws PersistenciaException, ValidacionException {
        if (prenda == null) {
            throw new ValidacionException("Debe seleccionar una prenda para eliminar.");
        }
        prendaDAO.eliminar(prenda.getCodigo());
    }
}