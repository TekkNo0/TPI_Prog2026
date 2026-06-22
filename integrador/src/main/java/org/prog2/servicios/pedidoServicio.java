package org.prog2.servicios;

import org.prog2.config.BaseDatos;
import org.prog2.entities.DetallePedido;
import org.prog2.entities.Pedido;
import org.prog2.enums.Estado;
import org.prog2.enums.FormaPago;
import org.prog2.exception.StockInvalido;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class pedidoServicio {

    public void crearPedido(Pedido pedido) throws StockInvalido {
        String sqlPedido = "INSERT INTO pedidos (usuario_id, fecha, estado, forma_pago, total, eliminado, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO detalles_pedido (pedido_id, producto_id, cantidad, subtotal, eliminado, created_at) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlUpdateStock = "UPDATE productos SET stock = stock - ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = BaseDatos.getConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement stmtPed = conn.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                stmtPed.setLong(1, pedido.getUsuario().getId());
                stmtPed.setDate(2, Date.valueOf(pedido.getFecha()));
                stmtPed.setString(3, pedido.getEstado().name());
                stmtPed.setString(4, pedido.getFormaPago().name());
                stmtPed.setDouble(5, pedido.getTotal());
                stmtPed.setBoolean(6, pedido.isEliminado());
                stmtPed.setTimestamp(7, Timestamp.valueOf(pedido.getCreatedAt()));

                stmtPed.executeUpdate();

                try (ResultSet rs = stmtPed.getGeneratedKeys()) {
                    if (rs.next()) {
                        pedido.setId(rs.getLong(1));
                    }
                }
            }


            try (PreparedStatement stmtDet = conn.prepareStatement(sqlDetalle);
                 PreparedStatement stmtStock = conn.prepareStatement(sqlUpdateStock)) {
                for (DetallePedido detalle : pedido.getDetalles()) {
                    if (detalle.getProducto().getStock() < detalle.getCantidad()) {
                        throw new StockInvalido("Error: Stock insuficiente para " + detalle.getProducto().getNombre() +
                                " (Disponible: " + detalle.getProducto().getStock() + ", Solicitado: " + detalle.getCantidad() + ")");
                    }


                    stmtDet.setLong(1, pedido.getId());
                    stmtDet.setLong(2, detalle.getProducto().getId());
                    stmtDet.setInt(3, detalle.getCantidad());
                    stmtDet.setDouble(4, detalle.getSubtotal());
                    stmtDet.setBoolean(5, false);
                    stmtDet.setTimestamp(6, Timestamp.valueOf(detalle.getCreatedAt()));
                    stmtDet.addBatch();


                    stmtStock.setInt(1, detalle.getCantidad());
                    stmtStock.setLong(2, detalle.getProducto().getId());
                    stmtStock.addBatch();
                }

                stmtDet.executeBatch();
                stmtStock.executeBatch();
            }

            conn.commit();
            System.out.println("Pedido y detalles registrados correctamente. ID Pedido: " + pedido.getId());

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); //
                    System.out.println("Transacción cancelada: " + e.getMessage());
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } catch (StockInvalido e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }

            throw e;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public List<Pedido> listarPedidos() {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT * FROM pedidos WHERE eliminado = false";
        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Pedido p = new Pedido();
                p.setId(rs.getLong("id"));
                p.setFecha(rs.getDate("fecha").toLocalDate());
                p.setEstado(Estado.valueOf(rs.getString("estado")));
                p.setFormaPago(FormaPago.valueOf(rs.getString("forma_pago")));
                p.setTotal(rs.getDouble("total"));
                lista.add(p);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar pedidos: " + e.getMessage());
        }
        return lista;
    }

    public void actualizarEstado(Long id, Estado nuevoEstado) {
        String sql = "UPDATE pedidos SET estado = ? WHERE id = ? AND eliminado = false";
        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nuevoEstado.name());
            stmt.setLong(2, id);
            int filas = stmt.executeUpdate();
            if (filas > 0) {
                System.out.println("Pedido actualizado");
            } else {
                System.out.println("No se encontró el pedido.");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void eliminarLogico(Long id) {
        String sql = "UPDATE pedidos SET eliminado = true WHERE id = ?";
        try (Connection conn = BaseDatos.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int filas = stmt.executeUpdate();
            if (filas > 0) {
                System.out.println("Pedido archivado.");
            } else {
                System.out.println("No se encontró el pedido.");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}