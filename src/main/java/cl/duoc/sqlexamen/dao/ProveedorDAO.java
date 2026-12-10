package cl.duoc.sqlexamen.dao;

import cl.duoc.sqlexamen.excepciones.PersistenciaException;
import cl.duoc.sqlexamen.excepciones.ValidacionException;
import cl.duoc.sqlexamen.modelo.Proveedor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDAO {

    public List<Proveedor> listarTodos() throws PersistenciaException {
        List<Proveedor> lista = new ArrayList<>();
        String sql = "SELECT id_proveedor, id_fiscal, nombre_marca, pais_origen FROM proveedor ORDER BY nombre_marca";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Proveedor(
                        rs.getInt("id_proveedor"),
                        rs.getString("id_fiscal"),
                        rs.getString("nombre_marca"),
                        rs.getString("pais_origen")
                ));
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al listar proveedores: " + e.getMessage(), e);
        }
        return lista;
    }

    public void insertar(Proveedor proveedor) throws PersistenciaException {
        String sql = "INSERT INTO proveedor (id_fiscal, nombre_marca, pais_origen) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, proveedor.getIdFiscal());
            ps.setString(2, proveedor.getNombreMarca());
            ps.setString(3, proveedor.getPaisOrigen());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar proveedor (verifique que el ID Fiscal no esté duplicado): " + e.getMessage(), e);
        }
    }
}