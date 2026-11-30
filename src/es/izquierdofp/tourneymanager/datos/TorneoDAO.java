/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;

import com.sun.jdi.connect.spi.Connection;
import es.izquierdofp.tourneymanager.modelo.Torneo;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author 2DAM
 */
public class TorneoDAO {
    public List<Torneo> listar() {

        List<Torneo> torneos = new ArrayList<>();

        String sql = "SELECT * FROM torneo ORDER BY fecha";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                torneos.add(mapear(rs));
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return torneos;
    }

    public List<Torneo> buscar(String texto) {

        List<Torneo> torneos = new ArrayList<>();

        String sql = "SELECT * FROM torneo "
                + "WHERE nombre LIKE ? COLLATE NOCASE "
                + "ORDER BY fecha";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + texto + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    torneos.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return torneos;
    }

    public Torneo obtener(int id) {

        String sql = "SELECT * FROM torneo WHERE id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapear(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return null;
    }

    public int insertar(Torneo torneo) {

        String sql = "INSERT INTO torneo "
                + "(nombre, juego_id, fecha, premio, online) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, torneo.getNombre());
            ps.setInt(2, torneo.getJuegoId());
            ps.setString(3, torneo.getFecha());
            ps.setDouble(4, torneo.getPremio());
            ps.setBoolean(5, torneo.isOnline());

            if (ps.executeUpdate() > 0) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {

                        torneo.setId(rs.getInt(1));

                        return torneo.getId();
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return -1;
    }

    public boolean actualizar(Torneo torneo) {

        String sql = "UPDATE torneo SET nombre = ?, "
                + "juego_id = ?, fecha = ?, premio = ?, "
                + "online = ? WHERE id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, torneo.getNombre());
            ps.setInt(2, torneo.getJuegoId());
            ps.setString(3, torneo.getFecha());
            ps.setDouble(4, torneo.getPremio());
            ps.setBoolean(5, torneo.isOnline());
            ps.setInt(6, torneo.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return false;
    }

    public boolean eliminar(int id) {

        String sql = "DELETE FROM torneo WHERE id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return false;
    }

    public int contar() {

        String sql = "SELECT COUNT(*) FROM torneo";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return 0;
    }

    private Torneo mapear(ResultSet rs) throws SQLException {

        Torneo torneo = new Torneo();

        torneo.setId(rs.getInt("id"));
        torneo.setNombre(rs.getString("nombre"));
        torneo.setJuegoId(rs.getInt("juego_id"));
        torneo.setFecha(rs.getString("fecha"));
        torneo.setPremio(rs.getDouble("premio"));
        torneo.setOnline(rs.getBoolean("online"));

        return torneo;
    }
    
}
