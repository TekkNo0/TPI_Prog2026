package org.prog2.servicios;

import org.prog2.config.BaseDatos;
import org.prog2.entities.Categoria;
import org.prog2.entities.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class productoServicio {

    public void crear(Producto producto) {
        if (producto.getPrecio() < 0 || producto.getStock() < 0) {
            System.out.println("Error: El precio y el stock no pueden ser negativos.");
            return;
        }

        String sql = "INSERT INTO productos (nombre, precio, descripcion, stock, imagen, disponible, categoria_id, eliminado, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, producto.getNombre());
            stmt.setDouble(2, producto.getPrecio());
            stmt.setString(3, producto.getDescripcion());
            stmt.setInt(4, producto.getStock());
            stmt.setString(5, producto.getImagen());
            stmt.setBoolean(6, producto.getDisponible());

            if (producto.getCategoria() != null) {
                stmt.setLong(7, producto.getCategoria().getId());
            } else {
                stmt.setNull(7, Types.BIGINT);
            }

            stmt.setBoolean(8, producto.isEliminado());
            stmt.setTimestamp(9, Timestamp.valueOf(producto.getCreatedAt()));

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    producto.setId(generatedKeys.getLong(1));
                    System.out.println("Producto '" + producto.getNombre() + "' creado con éxito. ID: " + producto.getId());
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al crear producto: " + e.getMessage());
        }
    }

    public List<Producto> listar() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.nombre AS categoria_nombre, c.descripcion AS categoria_desc " +
                "FROM productos p " +
                "LEFT JOIN categorias c ON p.categoria_id = c.id " +
                "WHERE p.eliminado = false";

        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Producto prod = new Producto();
                prod.setId(rs.getLong("id"));
                prod.setNombre(rs.getString("nombre"));
                prod.setPrecio(rs.getDouble("precio"));
                prod.setDescripcion(rs.getString("descripcion"));
                prod.setStock(rs.getInt("stock"));
                prod.setImagen(rs.getString("imagen"));
                prod.setDisponible(rs.getBoolean("disponible"));
                prod.setEliminado(rs.getBoolean("eliminado"));
                prod.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

                long catId = rs.getLong("categoria_id");
                if (!rs.wasNull()) {
                    Categoria cat = new Categoria();
                    cat.setId(catId);
                    cat.setNombre(rs.getString("categoria_nombre"));
                    cat.setDescripcion(rs.getString("categoria_desc"));
                    prod.setCategoria(cat);
                }

                lista.add(prod);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar productos: " + e.getMessage());
        }
        return lista;
    }

    public void editar(Long id, String nombre, Double precio, int stock, Long categoriaId) {
        if (precio < 0 || stock < 0) {
            System.out.println("Error: El precio y el stock no pueden ser negativos.");
            return;
        }

        String sql = "UPDATE productos SET nombre = ?, precio = ?, stock = ?, categoria_id = ? WHERE id = ? AND eliminado = false";
        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nombre);
            stmt.setDouble(2, precio);
            stmt.setInt(3, stock);
            if (categoriaId != null) {
                stmt.setLong(4, categoriaId);
            } else {
                stmt.setNull(4, Types.BIGINT);
            }
            stmt.setLong(5, id);

            int filas = stmt.executeUpdate();
            if (filas > 0) {
                System.out.println("Producto actualizado.");
            } else {
                System.out.println("No se encontró el producto o está eliminado.");
            }
        } catch (SQLException e) {
            System.out.println("Error al editar producto: " + e.getMessage());
        }
    }


    public void eliminarLogico(Long id) {
        String sql = "UPDATE productos SET eliminado = true WHERE id = ?";
        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            int filas = stmt.executeUpdate();
            if (filas > 0) {
                System.out.println("Producto eliminado.");
            } else {
                System.out.println("No se encontró el producto con ID: " + id);
            }
        } catch (SQLException e) {
            System.out.println("Error al eliminar: " + e.getMessage());
        }
    }
}