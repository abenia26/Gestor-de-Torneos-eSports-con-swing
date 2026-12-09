/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;

import java.sql.*;
import es.izquierdofp.tourneymanager.modelo.Rol;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Sergio
 */
public class RolDAO {
     public List<Rol> listar() {

        List<Rol> roles = new ArrayList<>();

        String sql = "SELECT * FROM rol ORDER BY id";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Rol rol = new Rol();

                rol.setId(rs.getInt("id"));
                rol.setNombre(rs.getString("nombre"));

                roles.add(rol);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return roles;
    }

    public Rol obtener(int id) {

        String sql = "SELECT * FROM rol WHERE id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Rol rol = new Rol();

                    rol.setId(rs.getInt("id"));
                    rol.setNombre(rs.getString("nombre"));

                    return rol;
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return null;
    }

    public int insertar(Rol rol) {

        String sql = "INSERT INTO rol (nombre) VALUES (?)";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, rol.getNombre());

            if (ps.executeUpdate() > 0) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {

                        rol.setId(rs.getInt(1));

                        return rol.getId();
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return -1;
    }

    public boolean actualizar(Rol rol) {

        String sql = "UPDATE rol SET nombre = ? WHERE id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rol.getNombre());
            ps.setInt(2, rol.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return false;
    }

    public boolean eliminar(int id) {

        String sql = "DELETE FROM rol WHERE id = ?";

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
        String sql = "SELECT COUNT(*) FROM rol";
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
}
