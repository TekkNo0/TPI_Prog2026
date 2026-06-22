package org.prog2.servicios;

import org.prog2.config.BaseDatos;
import org.prog2.entities.Categoria;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class categoriaServicio {

    public void crear(Categoria categoria) {
        String sql = "INSERT INTO categorias (nombre, descripcion, eliminado, created_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, categoria.getNombre());
            stmt.setString(2, categoria.getDescripcion());
            stmt.setBoolean(3, categoria.isEliminado());
            stmt.setTimestamp(4, Timestamp.valueOf(categoria.getCreatedAt()));

            stmt.executeUpdate();

            // Recuperamos el ID generado por la base de datos
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    categoria.setId(generatedKeys.getLong(1));
                    System.out.println("¡Categoría creada con éxito! ID asignado: " + categoria.getId());
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al crear categoría: " + e.getMessage());
        }
    }


    public List<Categoria> listar() {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT * FROM categorias WHERE eliminado = false";

        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Categoria cat = new Categoria();
                cat.setId(rs.getLong("id"));
                cat.setNombre(rs.getString("nombre"));
                cat.setDescripcion(rs.getString("descripcion"));
                cat.setEliminado(rs.getBoolean("eliminado"));
                cat.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                lista.add(cat);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar categorías: " + e.getMessage());
        }
        return lista;
    }

    public void editar(Long id, String nuevoNombre, String nuevaDescripcion) {
        String sql = "UPDATE categorias SET nombre = ?, descripcion = ? WHERE id = ? AND eliminado = false";
        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nuevoNombre);
            stmt.setString(2, nuevaDescripcion);
            stmt.setLong(3, id);

            int filasAfectadas = stmt.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("¡Categoría modificada correctamente!");
            } else {
                System.out.println("No se encontró la categoría con ID " + id + " o está eliminada.");
            }
        } catch (SQLException e) {
            System.out.println("Error al editar categoría: " + e.getMessage());
        }
    }

    public void eliminarLogico(Long id) {
        String sql = "UPDATE categorias SET eliminado = true WHERE id = ?";
        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            int filasAfectadas = stmt.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("¡Categoría eliminada lógicamente del sistema!");
            } else {
                System.out.println("No se encontró ninguna categoría con el ID: " + id);
            }
        } catch (SQLException e) {
            System.out.println("Error al eliminar categoría: " + e.getMessage());
        }
    }
}