package org.prog2.config;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class StarterBaseDatos {

    public static void inicializar() {
        System.out.println("Verificando la base de datos local...");

        try (Connection connServer = BaseDatos.getConexionServidor();
             Statement stmt = connServer.createStatement()) {

            // 1. Crear la base de datos si el profe no la tiene
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS food_store;");

            // Usamos la base de datos recién creada o existente
            stmt.executeUpdate("USE food_store;");

            // 2. Crear tabla Categorías
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS categorias (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    nombre VARCHAR(100) NOT NULL,
                    descripcion VARCHAR(255),
                    eliminado BOOLEAN DEFAULT FALSE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);

            // 3. Crear tabla Productos
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS productos (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    nombre VARCHAR(100) NOT NULL,
                    precio DOUBLE NOT NULL,
                    descripcion VARCHAR(255),
                    stock INT NOT NULL,
                    imagen VARCHAR(255),
                    disponible BOOLEAN DEFAULT TRUE,
                    categoria_id BIGINT,
                    eliminado BOOLEAN DEFAULT FALSE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (categoria_id) REFERENCES categorias(id)
                );
            """);

            // 4. Crear tabla Usuarios
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS usuarios (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    nombre VARCHAR(100) NOT NULL,
                    apellido VARCHAR(100) NOT NULL,
                    mail VARCHAR(150) NOT NULL UNIQUE,
                    celular VARCHAR(50),
                    contrasena VARCHAR(255) NOT NULL,
                    rol ENUM('ADMIN', 'USUARIO') NOT NULL,
                    eliminado BOOLEAN DEFAULT FALSE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);

            // 5. Crear tabla Pedidos
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS pedidos (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    usuario_id BIGINT NOT NULL,
                    fecha DATE NOT NULL,
                    estado ENUM('PENDIENTE', 'CONFIRMADO', 'TERMINADO', 'CANCELADO') NOT NULL,
                    forma_pago ENUM('TARJETA', 'TRANSFERENCIA', 'EFECTIVO') NOT NULL,
                    total DOUBLE DEFAULT 0.0,
                    eliminado BOOLEAN DEFAULT FALSE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
                );
            """);

            // 6. Crear tabla Detalles_Pedido
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS detalles_pedido (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    pedido_id BIGINT NOT NULL,
                    producto_id BIGINT NOT NULL,
                    cantidad INT NOT NULL,
                    subtotal DOUBLE NOT NULL,
                    eliminado BOOLEAN DEFAULT FALSE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE,
                    FOREIGN KEY (producto_id) REFERENCES productos(id)
                );
            """);

            System.out.println("Base de datos verificada/creada con éxito.");

        } catch (SQLException e) {
            System.out.println("Error crítico al inicializar la base de datos: " + e.getMessage());
            System.out.println("Asegurate de tener el MySQL de XAMPP encendido.");
        }
    }
}