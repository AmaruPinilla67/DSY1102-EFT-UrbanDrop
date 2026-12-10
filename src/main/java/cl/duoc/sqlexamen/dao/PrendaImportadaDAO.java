package cl.duoc.sqlexamen.dao;

import cl.duoc.sqlexamen.excepciones.PersistenciaException;
import cl.duoc.sqlexamen.excepciones.ValidacionException;
import cl.duoc.sqlexamen.modelo.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrendaImportadaDAO {

    public List<PrendaImportada> listarTodas() throws PersistenciaException {
        List<PrendaImportada> lista = new ArrayList<>();
        String sql = "SELECT p.codigo, p.nombre_modelo, p.talla_origen, p.precio_base, " +
                     "p.ancho_pecho_cm, p.tipo_corte, p.cintura_cm, p.largo_pierna_cm, " +
                     "t.nombre_tipo, e.nombre_estado, " +
                     "pr.id_proveedor, pr.id_fiscal, pr.nombre_marca, pr.pais_origen " +
                     "FROM prenda_importada p " +
                     "INNER JOIN tipo_prenda t ON p.id_tipo = t.id_tipo " +
                     "INNER JOIN estado_prenda e ON p.id_estado = e.id_estado " +
                     "INNER JOIN proveedor pr ON p.id_proveedor = pr.id_proveedor " +
                     "ORDER BY p.codigo ASC";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Proveedor prov = new Proveedor(
                        rs.getInt("id_proveedor"),
                        rs.getString("id_fiscal"),
                        rs.getString("nombre_marca"),
                        rs.getString("pais_origen")
                );

                String tipo = rs.getString("nombre_tipo");
                if ("PrendaSuperior".equals(tipo)) {
                    lista.add(new PrendaSuperior(
                            rs.getString("codigo"),
                            rs.getString("nombre_modelo"),
                            rs.getString("talla_origen"),
                            rs.getInt("precio_base"),
                            rs.getString("nombre_estado"),
                            prov,
                            rs.getDouble("ancho_pecho_cm"),
                            rs.getString("tipo_corte")
                    ));
                } else {
                    lista.add(new PrendaInferior(
                            rs.getString("codigo"),
                            rs.getString("nombre_modelo"),
                            rs.getString("talla_origen"),
                            rs.getInt("precio_base"),
                            rs.getString("nombre_estado"),
                            prov,
                            rs.getDouble("cintura_cm"),
                            rs.getDouble("largo_pierna_cm")
                    ));
                }
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al obtener las prendas desde MySQL: " + e.getMessage(), e);
        }
        return lista;
    }

    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM prenda_importada WHERE codigo = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar duplicidad de código: " + e.getMessage(), e);
        }
    }

    public void insertar(PrendaImportada prenda) throws PersistenciaException {
        String sql = "INSERT INTO prenda_importada " +
                     "(codigo, nombre_modelo, talla_origen, precio_base, id_tipo, id_estado, id_proveedor, " +
                     "ancho_pecho_cm, tipo_corte, cintura_cm, largo_pierna_cm) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, prenda.getCodigo());
            ps.setString(2, prenda.getNombreModelo());
            ps.setString(3, prenda.getTallaOrigen());
            ps.setInt(4, prenda.getPrecioBase());
            ps.setInt(5, prenda instanceof PrendaSuperior ? 1 : 2);
            ps.setInt(6, obtenerIdEstado(prenda.getEstado()));
            ps.setInt(7, prenda.getProveedor().getIdProveedor());

            if (prenda instanceof PrendaSuperior) {
                PrendaSuperior sup = (PrendaSuperior) prenda;
                ps.setDouble(8, sup.getAnchoPechoCm());
                ps.setString(9, sup.getTipoCorte());
                ps.setNull(10, Types.DECIMAL);
                ps.setNull(11, Types.DECIMAL);
            } else if (prenda instanceof PrendaInferior) {
                PrendaInferior inf = (PrendaInferior) prenda;
                ps.setNull(8, Types.DECIMAL);
                ps.setNull(9, Types.VARCHAR);
                ps.setDouble(10, inf.getCinturaCm());
                ps.setDouble(11, inf.getLargoPiernaCm());
            }

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar la prenda en base de datos: " + e.getMessage(), e);
        }
    }

    public void actualizar(PrendaImportada prenda) throws PersistenciaException {
        String sql = "UPDATE prenda_importada " +
                     "SET nombre_modelo = ?, talla_origen = ?, precio_base = ?, id_estado = ?, id_proveedor = ?, " +
                     "ancho_pecho_cm = ?, tipo_corte = ?, cintura_cm = ?, largo_pierna_cm = ? " +
                     "WHERE codigo = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, prenda.getNombreModelo());
            ps.setString(2, prenda.getTallaOrigen());
            ps.setInt(3, prenda.getPrecioBase());
            ps.setInt(4, obtenerIdEstado(prenda.getEstado()));
            ps.setInt(5, prenda.getProveedor().getIdProveedor());

            if (prenda instanceof PrendaSuperior) {
                PrendaSuperior sup = (PrendaSuperior) prenda;
                ps.setDouble(6, sup.getAnchoPechoCm());
                ps.setString(7, sup.getTipoCorte());
                ps.setNull(8, Types.DECIMAL);
                ps.setNull(9, Types.DECIMAL);
            } else if (prenda instanceof PrendaInferior) {
                PrendaInferior inf = (PrendaInferior) prenda;
                ps.setNull(6, Types.DECIMAL);
                ps.setNull(7, Types.VARCHAR);
                ps.setDouble(8, inf.getCinturaCm());
                ps.setDouble(9, inf.getLargoPiernaCm());
            }

            ps.setString(10, prenda.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la prenda: " + e.getMessage(), e);
        }
    }

    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM prenda_importada WHERE codigo = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la prenda: " + e.getMessage(), e);
        }
    }

    private int obtenerIdEstado(String nombreEstado) {
        switch (nombreEstado) {
            case "En tránsito": return 1;
            case "En revisión de tallaje": return 2;
            case "Disponible en tienda": return 3;
            case "Vendida": return 4;
            default: return 1;
        }
    }
}