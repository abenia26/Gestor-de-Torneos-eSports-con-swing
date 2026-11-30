/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;

import es.izquierdofp.tourneymanager.modelo.Inscripcion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InscripcionDAO {

    public List<Inscripcion> listar() {

        List<Inscripcion> inscripciones = new ArrayList<>();

        String sql = "SELECT * FROM inscripcion "
                + "ORDER BY torneo_id, posicion IS NULL, posicion";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                inscripciones.add(mapear(rs));
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return inscripciones;
    }

    public Inscripcion obtener(int id) {

        String sql = "SELECT * FROM inscripcion WHERE id = ?";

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

    public int insertar(Inscripcion i) {

        String sql = "INSERT INTO inscripcion "
                + "(equipo_id, torneo_id, posicion) "
                + "SELECT ?, ?, ? "
                + "WHERE (SELECT COUNT(*) FROM inscripcion "
                + "WHERE torneo_id = ?) < 16 "
                + "AND NOT EXISTS (SELECT 1 FROM inscripcion "
                + "WHERE torneo_id = ? AND posicion = ?)";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, i.getEquipoId());
            ps.setInt(2, i.getTorneoId());
            ps.setObject(3, i.getPosicion());
            ps.setInt(4, i.getTorneoId());
            ps.setInt(5, i.getTorneoId());
            ps.setObject(6, i.getPosicion());

            if (ps.executeUpdate() > 0) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {

                        i.setId(rs.getInt(1));
                        return i.getId();
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return -1;
    }

    public boolean actualizar(Inscripcion i) {

        String sql = "UPDATE inscripcion SET equipo_id = ?, "
                + "torneo_id = ?, posicion = ? WHERE id = ? "
                + "AND (SELECT COUNT(*) FROM inscripcion "
                + "WHERE torneo_id = ? AND id <> ?) < 16 "
                + "AND NOT EXISTS (SELECT 1 FROM inscripcion "
                + "WHERE torneo_id = ? AND posicion = ? "
                + "AND id <> ?)";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, i.getEquipoId());
            ps.setInt(2, i.getTorneoId());
            ps.setObject(3, i.getPosicion());
            ps.setInt(4, i.getId());
            ps.setInt(5, i.getTorneoId());
            ps.setInt(6, i.getId());
            ps.setInt(7, i.getTorneoId());
            ps.setObject(8, i.getPosicion());
            ps.setInt(9, i.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return false;
    }

    public boolean eliminar(int id) {

        String sql = "DELETE FROM inscripcion WHERE id = ?";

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

        String sql = "SELECT COUNT(*) FROM inscripcion";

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

    public List<Inscripcion> listarPorEquipo(int equipoId) {

        List<Inscripcion> inscripciones = new ArrayList<>();

        String sql = "SELECT * FROM inscripcion "
                + "WHERE equipo_id = ? "
                + "ORDER BY torneo_id, posicion";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, equipoId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    inscripciones.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return inscripciones;
    }

    public List<Inscripcion> listarPorTorneo(int torneoId) {

        List<Inscripcion> inscripciones = new ArrayList<>();

        String sql = "SELECT * FROM inscripcion "
                + "WHERE torneo_id = ? "
                + "ORDER BY posicion IS NULL, posicion";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, torneoId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    inscripciones.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return inscripciones;
    }

    private Inscripcion mapear(ResultSet rs) throws SQLException {

        Inscripcion i = new Inscripcion();

        i.setId(rs.getInt("id"));
        i.setEquipoId(rs.getInt("equipo_id"));
        i.setTorneoId(rs.getInt("torneo_id"));

        int posicion = rs.getInt("posicion");

        if (rs.wasNull()) {
            i.setPosicion(null);
        } else {
            i.setPosicion(posicion);
        }

        return i;
    }
}
