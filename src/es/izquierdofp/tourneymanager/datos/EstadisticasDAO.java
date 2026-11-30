/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;

import java.sql.*;
import java.util.Map;
import java.util.LinkedHashMap;

public class EstadisticasDAO {

    public int equiposInscritos(int torneoId) {

        String sql = "SELECT COUNT(*) FROM inscripcion "
                + "WHERE torneo_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, torneoId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return 0;
    }

    public double premioTotal() {

        String sql = "SELECT COALESCE(SUM(premio), 0) FROM torneo";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return 0;
    }

    public Map<String, Integer> ranking() {

        Map<String, Integer> ranking = new LinkedHashMap<>();

        String sql = "SELECT e.nombre, "
                + "SUM(CASE "
                + "WHEN i.posicion = 1 THEN 10 "
                + "WHEN i.posicion = 2 THEN 6 "
                + "WHEN i.posicion = 3 THEN 4 "
                + "WHEN i.posicion IS NOT NULL THEN 1 "
                + "ELSE 0 END) AS puntos "
                + "FROM equipo e "
                + "LEFT JOIN inscripcion i ON e.id = i.equipo_id "
                + "GROUP BY e.id, e.nombre "
                + "ORDER BY puntos DESC, e.nombre ASC";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String nombre = rs.getString("nombre");
                int puntos = rs.getInt("puntos");

                ranking.put(nombre, puntos);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return ranking;
    }
}
