/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;
import es.izquierdofp.tourneymanager.modelo.Equipo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Abenia
 */
public class EquipoDAO {

    public List<Equipo> listar() {
        List<Equipo> lista = new ArrayList<>();
        String sql = "SELECT * FROM equipo ORDER BY nombre";
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(mapear(r));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public List<Equipo> buscar(String texto) {
        List<Equipo> lista = new ArrayList<>();
        String sql = "SELECT * FROM equipo WHERE nombre LIKE ? OR ciudad LIKE ? ORDER BY nombre";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            ps.setString(2, "%" + texto + "%");
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) lista.add(mapear(r));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public Equipo obtener(int id) {
        String sql = "SELECT * FROM equipo WHERE id = ?";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) return mapear(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public int insertar(Equipo eq) {
        String sql = "INSERT INTO equipo (nombre, ciudad, fundacion, logo) VALUES (?, ?, ?, ?)";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, eq.getNombre());
            ps.setString(2, eq.getCiudad());
            ps.setInt(3, eq.getFundacion());
            ps.setString(4, eq.getLogo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    eq.setId(rs.getInt(1));
                    return eq.getId();
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public boolean actualizar(Equipo eq) {
        String sql = "UPDATE equipo SET nombre = ?, ciudad = ?, fundacion = ?, logo = ? WHERE id = ?";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, eq.getNombre());
            ps.setString(2, eq.getCiudad());
            ps.setInt(3, eq.getFundacion());
            ps.setString(4, eq.getLogo());
            ps.setInt(5, eq.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM equipo WHERE id = ?";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int contar() {
        String sql = "SELECT COUNT(*) FROM equipo";
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            if (r.next()) return r.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Equipo mapear(ResultSet r) throws SQLException {
        Equipo eq = new Equipo();
        eq.setId(r.getInt("id"));
        eq.setNombre(r.getString("nombre"));
        eq.setCiudad(r.getString("ciudad"));
        eq.setFundacion(r.getInt("fundacion"));
        eq.setLogo(r.getString("logo"));
        return eq;
    }
}