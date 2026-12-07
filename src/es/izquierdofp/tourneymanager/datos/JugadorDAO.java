/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;
import es.izquierdofp.tourneymanager.modelo.Jugador;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Abenia
 */
public class JugadorDAO {

    public List<Jugador> listar() {
        List<Jugador> lista = new ArrayList<>();
        String sql = "SELECT * FROM jugador ORDER BY equipo_id, nick";
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            while (r.next()) lista.add(mapear(r));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public List<Jugador> buscar(String texto) {
        List<Jugador> lista = new ArrayList<>();
        String sql = "SELECT * FROM jugador WHERE nick LIKE ? OR nombre LIKE ? ORDER BY equipo_id, nick";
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

    public List<Jugador> listarPorEquipo(int equipoId) {
        List<Jugador> lista = new ArrayList<>();
        String sql = "SELECT * FROM jugador WHERE equipo_id = ? ORDER BY nick";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, equipoId);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) lista.add(mapear(r));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public Jugador obtener(int id) {
        String sql = "SELECT * FROM jugador WHERE id = ?";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) return mapear(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public int insertar(Jugador j) {
        if (contarPorEquipo(j.getEquipoId()) >= 7) {
            return -1;
        }
        String sql = "INSERT INTO jugador (equipo_id, rol_id, nick, nombre, edad) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, j.getEquipoId());
            ps.setInt(2, j.getRolId());
            ps.setString(3, j.getNick());
            ps.setString(4, j.getNombre());
            ps.setInt(5, j.getEdad());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    j.setId(rs.getInt(1));
                    return j.getId();
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public boolean actualizar(Jugador j) {
        Jugador actual = obtener(j.getId());
        if (actual == null) {
            return false;
        }
        if (actual.getEquipoId() != j.getEquipoId() && contarPorEquipo(j.getEquipoId()) >= 7) {
            return false;
        }
        String sql = "UPDATE jugador SET equipo_id = ?, rol_id = ?, nick = ?, nombre = ?, edad = ? WHERE id = ?";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, j.getEquipoId());
            ps.setInt(2, j.getRolId());
            ps.setString(3, j.getNick());
            ps.setString(4, j.getNombre());
            ps.setInt(5, j.getEdad());
            ps.setInt(6, j.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM jugador WHERE id = ?";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int contar() {
        String sql = "SELECT COUNT(*) FROM jugador";
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            if (r.next()) return r.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private int contarPorEquipo(int equipoId) {
        String sql = "SELECT COUNT(*) FROM jugador WHERE equipo_id = ?";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, equipoId);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) return r.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Jugador mapear(ResultSet r) throws SQLException {
        Jugador j = new Jugador();
        j.setId(r.getInt("id"));
        j.setEquipoId(r.getInt("equipo_id"));
        j.setRolId(r.getInt("rol_id"));
        j.setNick(r.getString("nick"));
        j.setNombre(r.getString("nombre"));
        j.setEdad(r.getInt("edad"));
        return j;
    }
}
