package org.prog2.servicios;

import org.prog2.config.BaseDatos;
import org.prog2.entities.Usuario;
import org.prog2.enums.Rol;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class usuarioServicio {

    public void crear(Usuario usuario) {
        if (existeMail(usuario.getMail())) {
            System.out.println("Error: El mail '" + usuario.getMail() + "' ya se encuentra registrado.");
            return;
        }

        String sql = "INSERT INTO usuarios (nombre, apellido, mail, celular, contrasena, rol, eliminado, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getApellido());
            stmt.setString(3, usuario.getMail());
            stmt.setString(4, usuario.getCelular());
            stmt.setString(5, usuario.getContraseña());
            stmt.setString(6, usuario.getRol().name()); // Guardamos el String del Enum
            stmt.setBoolean(7, usuario.isEliminado());
            stmt.setTimestamp(8, Timestamp.valueOf(usuario.getCreatedAt()));

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    usuario.setId(generatedKeys.getLong(1));
                    System.out.println("Usuario creado. ID: " + usuario.getId());
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al crear usuario: " + e.getMessage());
        }
    }

    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE eliminado = false";
        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Usuario usr = new Usuario();
                usr.setId(rs.getLong("id"));
                usr.setNombre(rs.getString("nombre"));
                usr.setApellido(rs.getString("apellido"));
                usr.setMail(rs.getString("mail"));
                usr.setCelular(rs.getString("celular"));
                usr.setContraseña(rs.getString("contrasena"));
                usr.setRol(Rol.valueOf(rs.getString("rol"))); // Convertimos String a Enum
                usr.setEliminado(rs.getBoolean("eliminated"));
                usr.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                lista.add(usr);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar usuarios: " + e.getMessage());
        }
        return lista;
    }

    public void editar(Long id, String nombre, String apellido, String celular) {
        String sql = "UPDATE usuarios SET nombre = ?, apellido = ?, celular = ? WHERE id = ? AND eliminado = false";
        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nombre);
            stmt.setString(2, apellido);
            stmt.setString(3, celular);
            stmt.setLong(4, id);

            int filas = stmt.executeUpdate();
            if (filas > 0) {
                System.out.println("¡Usuario actualizado correctamente!");
            } else {
                System.out.println("No se encontró el usuario o está eliminado.");
            }
        } catch (SQLException e) {
            System.out.println("Error al editar usuario: " + e.getMessage());
        }
    }

    public void eliminarLogico(Long id) {
        String sql = "UPDATE usuarios SET eliminado = true WHERE id = ?";
        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            int filas = stmt.executeUpdate();
            if (filas > 0) {
                System.out.println("Usuario eliminado.");
            } else {
                System.out.println("No se encontró el usuario con ID: " + id);
            }
        } catch (SQLException e) {
            System.out.println("Error al eliminar usuario: " + e.getMessage());
        }
    }

    private boolean existeMail(String mail) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE mail = ? AND eliminado = false";
        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, mail);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al validar unicidad de mail: " + e.getMessage());
        }
        return false;
    }
}