/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;     
import java.time.LocalDate; 
/**
 *
 * @author Abenia
 */



public class DatabaseManager {

    private static String rutaBD = System.getProperty("user.home") + File.separator + ".tourneymanager" + File.separator + "tourneymanager.db";

    public static void setRutaBD(String ruta) {
        rutaBD = ruta;
    }

    public static Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection("jdbc:sqlite:" + rutaBD);
        Statement s = c.createStatement();
        s.execute("PRAGMA foreign_keys = ON");
        s.close();
        return c;
    }

    public static void inicializar() {
        File carpeta = new File(rutaBD).getParentFile();
        if (carpeta != null && !carpeta.exists()) {
            carpeta.mkdirs();
        }
        try (Connection c = getConnection();
             Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS juego (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL UNIQUE)");
            s.execute("CREATE TABLE IF NOT EXISTS rol (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL UNIQUE)");
            s.execute("CREATE TABLE IF NOT EXISTS equipo (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL UNIQUE, ciudad TEXT NOT NULL, fundacion INTEGER NOT NULL CHECK (fundacion BETWEEN 1990 AND 2100), logo TEXT)");
            s.execute("CREATE TABLE IF NOT EXISTS torneo (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL, juego_id INTEGER NOT NULL REFERENCES juego(id) ON DELETE RESTRICT, fecha TEXT NOT NULL, premio REAL NOT NULL CHECK (premio >= 0), online INTEGER NOT NULL DEFAULT 0 CHECK (online IN (0,1)))");
            s.execute("CREATE TABLE IF NOT EXISTS inscripcion (id INTEGER PRIMARY KEY AUTOINCREMENT, equipo_id INTEGER NOT NULL REFERENCES equipo(id) ON DELETE CASCADE, torneo_id INTEGER NOT NULL REFERENCES torneo(id) ON DELETE CASCADE, posicion INTEGER CHECK (posicion IS NULL OR posicion >= 1), UNIQUE (equipo_id, torneo_id))");
            s.execute("CREATE TABLE IF NOT EXISTS jugador (id INTEGER PRIMARY KEY AUTOINCREMENT, equipo_id INTEGER NOT NULL REFERENCES equipo(id) ON DELETE CASCADE, rol_id INTEGER NOT NULL REFERENCES rol(id) ON DELETE RESTRICT, nick TEXT NOT NULL UNIQUE, nombre TEXT NOT NULL, edad INTEGER NOT NULL CHECK (edad BETWEEN 14 AND 60))");

            if (contar(c, "SELECT COUNT(*) FROM juego") == 0) {
                insertarDatosPrueba(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static int contar(Connection c, String sql) throws SQLException {
        try (Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            if (r.next()) return r.getInt(1);
        }
        return 0;
    }

    private static void insertarDatosPrueba(Connection c) throws SQLException {
        insertarNombre(c, "juego", "League of Legends");
        insertarNombre(c, "juego", "Valorant");
        insertarNombre(c, "juego", "Rocket League");
        insertarNombre(c, "juego", "EA Sports FC");
        insertarNombre(c, "juego", "Fortnite");

        insertarNombre(c, "rol", "Capitán");
        insertarNombre(c, "rol", "Titular");
        insertarNombre(c, "rol", "Suplente");
        insertarNombre(c, "rol", "Entrenador");

        insertarEquipo(c, "Helios Heat", "Zaragoza", 2018);
        insertarEquipo(c, "CIA Wolves", "Huesca", 2020);
        insertarEquipo(c, "Utebo Magic", "Zaragoza", 2019);
        insertarEquipo(c, "Boscos Cavaliers", "Zaragoza", 2016);
        insertarEquipo(c, "Tardienta Esports", "Zaragoza", 2021);
        insertarEquipo(c, "Calasanz Wizards", "Zaragoza", 2017);
        insertarEquipo(c, "Calatayud Raptors", "Calatayud", 2022);
        insertarEquipo(c, "Alcaniz Kings", "Teruel", 2023);

        insertarJugador(c, 1, 1, "DrakeZGZ", "Pablo Martín", 22);
        insertarJugador(c, 1, 2, "Ember", "Hector Abenia", 19);
        insertarJugador(c, 1, 2, "Scaly", "Iván Torres", 21);
        insertarJugador(c, 1, 3, "Ashen", "Raúl Pérez", 17);
        insertarJugador(c, 1, 4, "CoachFlame", "Marta Ruiz", 34);
        insertarJugador(c, 2, 1, "AlphaHowl", "Sergio Sarasa", 24);
        insertarJugador(c, 2, 2, "Fang", "Andrea Sanz", 20);
        insertarJugador(c, 2, 2, "Moonbite", "Diego Pola", 18);
        insertarJugador(c, 2, 3, "Pup", "Guillermo Tolosana", 16);
        insertarJugador(c, 3, 1, "Kronos", "Álvaro Martin", 25);
        insertarJugador(c, 3, 2, "Atlas", "Nerea Bulo", 22);
        insertarJugador(c, 3, 2, "Hyperion", "Jorge Royo", 23);
        insertarJugador(c, 4, 1, "RiverKing", "Daniel Ortego", 27);
        insertarJugador(c, 4, 2, "Flow", "Paula Celma", 21);
        insertarJugador(c, 4, 2, "Current", "Adrián Lopez", 20);
        insertarJugador(c, 4, 2, "Delta", "Clara Noval", 19);
        insertarJugador(c, 4, 3, "Splash", "Mario Subias", 15);
        insertarJugador(c, 4, 4, "CoachEbro", "Javier Perez", 41);
        insertarJugador(c, 5, 1, "Cierzo", "Rubén Perez", 23);
        insertarJugador(c, 5, 2, "Peak", "Sara Bolea", 18);
        insertarJugador(c, 5, 2, "Summit", "Ibai Gomez", 20);
        insertarJugador(c, 5, 3, "Rocky", "Alba Romero", 16);
        insertarJugador(c, 6, 1, "Aneto", "Manuel Sanz", 26);
        insertarJugador(c, 6, 2, "Glacier", "Irene Mangas", 22);
        insertarJugador(c, 6, 2, "Snowfall", "Carlos Cocian", 24);
        insertarJugador(c, 6, 2, "Frost", "Elena Pascual", 21);
        insertarJugador(c, 6, 4, "CoachPirineo", "Luis Luca", 38);
        insertarJugador(c, 7, 1, "RaptorX", "Víctor Lacasa", 20);
        insertarJugador(c, 7, 2, "Claw", "Laura Benedí", 19);
        insertarJugador(c, 7, 3, "Talon", "Samuel Monreal", 17);
        insertarJugador(c, 8, 1, "Barrio", "Adrián Sancho", 21);
        insertarJugador(c, 8, 2, "Tranvía", "Noelia Franco", 18);
        insertarJugador(c, 8, 2, "Delicious", "Marcos Perez", 20);
        insertarJugador(c, 8, 3, "Rookie", "Jaime Soler", 14);
        
        LocalDate hoy = LocalDate.now();
        insertarTorneo(c, "Copa Pilar LoL", 1, hoy.minusDays(60), 500, false);         
        insertarTorneo(c, "Valorant Cierzo Cup", 2, hoy.minusDays(30), 300, true);     
        insertarTorneo(c, "Rocket Ebro Series", 3, hoy.minusDays(10), 200, true);      
        insertarTorneo(c, "EA FC Aragon Open", 4, hoy.plusDays(3), 250, false);        
        insertarTorneo(c, "Fortnite Winter Clash", 5, hoy.plusDays(30), 400, true);   
        insertarTorneo(c, "Liga Aragon LoL Finals", 1, hoy.plusDays(60), 1000, false); 

        insertarInscripcion(c, 1, 1, 1);
        insertarInscripcion(c, 4, 1, 2);
        insertarInscripcion(c, 2, 1, 3);
        insertarInscripcion(c, 6, 1, 4);
        insertarInscripcion(c, 3, 1, 5);
        insertarInscripcion(c, 8, 1, 6);
        insertarInscripcion(c, 2, 2, 1);
        insertarInscripcion(c, 1, 2, 2);
        insertarInscripcion(c, 5, 2, 3);
        insertarInscripcion(c, 7, 2, 4);
        insertarInscripcion(c, 4, 2, 5);
        insertarInscripcion(c, 6, 3, 1);
        insertarInscripcion(c, 3, 3, 2);
        insertarInscripcion(c, 1, 3, 3);
        insertarInscripcion(c, 8, 3, 4);

        insertarInscripcion(c, 1, 4, null);
        insertarInscripcion(c, 2, 4, null);
        insertarInscripcion(c, 5, 4, null);
        insertarInscripcion(c, 7, 4, null);
        insertarInscripcion(c, 3, 5, null);
        insertarInscripcion(c, 4, 5, null);

    }

    private static void insertarNombre(Connection c, String tabla, String nombre) throws SQLException {
        String sql = "INSERT INTO " + tabla + " (nombre) VALUES (?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.executeUpdate();
        }
    }

    private static void insertarEquipo(Connection c, String nombre, String ciudad, int fundacion) throws SQLException {
        String sql = "INSERT INTO equipo (nombre, ciudad, fundacion) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, ciudad);
            ps.setInt(3, fundacion);
            ps.executeUpdate();
        }
    }

    private static void insertarJugador(Connection c, int equipoId, int rolId, String nick, String nombre, int edad) throws SQLException {
        String sql = "INSERT INTO jugador (equipo_id, rol_id, nick, nombre, edad) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, equipoId);
            ps.setInt(2, rolId);
            ps.setString(3, nick);
            ps.setString(4, nombre);
            ps.setInt(5, edad);
            ps.executeUpdate();
        }
    }
    
    private static void insertarTorneo(Connection c, String nombre, int juegoId, LocalDate fecha, double premio, boolean online) throws SQLException {
        String sql = "INSERT INTO torneo (nombre, juego_id, fecha, premio, online) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, juegoId);
            ps.setString(3, fecha.toString());
            ps.setDouble(4, premio);
            ps.setInt(5, online ? 1 : 0);
            ps.executeUpdate();
        }
    }
    
    private static void insertarInscripcion(Connection c, int equipoId, int torneoId, Integer posicion) throws SQLException {
        String sql = "INSERT INTO inscripcion (equipo_id, torneo_id, posicion) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, equipoId);
            ps.setInt(2, torneoId);
            if (posicion == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, posicion);
            }
            ps.executeUpdate();
        }
    }
    
}
    
    
 