package org.prog2;

import org.prog2.entities.Categoria;
import org.prog2.entities.Producto;
import org.prog2.entities.Usuario;
import org.prog2.entities.Pedido;
import org.prog2.enums.Estado;
import org.prog2.enums.FormaPago;
import org.prog2.enums.Rol;
import org.prog2.exception.StockInvalido;
import org.prog2.servicios.categoriaServicio;
import org.prog2.servicios.productoServicio;
import org.prog2.servicios.usuarioServicio;
import org.prog2.servicios.pedidoServicio;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final categoriaServicio categoriaService = new categoriaServicio();
    private static final productoServicio productoService = new productoServicio();
    private static final usuarioServicio usuarioService = new usuarioServicio();
    private static final pedidoServicio pedidoService = new pedidoServicio();

    public static void main(String[] args) {

        org.prog2.config.StarterBaseDatos.inicializar();

        int opcion = -1;
        do {
            try {
                System.out.println("\n=== SISTEMA DE PEDIDOS (FOOD STORE) ===");
                System.out.println("1. Categorías");
                System.out.println("2. Productos");
                System.out.println("3. Usuarios");
                System.out.println("4. Pedidos");
                System.out.println("0. Salir");
                System.out.print("Seleccione una opción: ");

                opcion = leerEntero();

                switch (opcion) {
                    case 1 -> menuCategorias();
                    case 2 -> menuProductos();
                    case 3 -> menuUsuarios();
                    case 4 -> menuPedidos();
                    case 0 -> System.out.println("¡Gracias por usar Food Store!");
                    default -> System.out.println("Opción inválida. Intente nuevamente.");
                }
            } catch (Exception e) {
                System.out.println("Ocurrió un error inesperado: " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private static void menuCategorias() {
        int opcion;
        do {
            System.out.println("\n=== GESTIÓN DE CATEGORÍAS ===");
            System.out.println("1. Listar categorías");
            System.out.println("2. Crear categoría");
            System.out.println("3. Editar categoría");
            System.out.println("4. Eliminar categoría (Baja lógica)");
            System.out.println("0. Volver al menú principal");
            System.out.print("Seleccione: ");
            opcion = leerEntero();

            switch (opcion) {
                case 1 -> {
                    List<Categoria> lista = categoriaService.listar();
                    if (lista.isEmpty()) {
                        System.out.println("No hay categorías cargadas.");
                    } else {
                        lista.forEach(System.out::println); // Corregido con ::
                    }
                }
                case 2 -> {
                    System.out.print("Nombre de la categoría: ");
                    String nombre = scanner.nextLine();
                    System.out.print("Descripción: ");
                    String desc = scanner.nextLine();
                    if (nombre.trim().isEmpty()) {
                        System.out.println("❌ El nombre no puede estar vacío.");
                        break;
                    }
                    categoriaService.crear(new Categoria(nombre, desc));
                }
                case 3 -> {
                    System.out.print("Ingrese el ID de la categoría a editar: ");
                    Long id = (long) leerEntero();
                    System.out.print("Nuevo Nombre: ");
                    String nombre = scanner.nextLine();
                    System.out.print("Nueva Descripción: ");
                    String desc = scanner.nextLine();
                    categoriaService.editar(id, nombre, desc);
                }
                case 4 -> {
                    System.out.print("Ingrese el ID de la categoría a eliminar: ");
                    Long id = (long) leerEntero();
                    System.out.print("¿Está seguro? (S/N): ");
                    String conf = scanner.nextLine();
                    if (conf.equalsIgnoreCase("S")) {
                        categoriaService.eliminarLogico(id);
                    } else {
                        System.out.println("Operación cancelada.");
                    }
                }
            }
        } while (opcion != 0);
    }

    private static void menuProductos() {
        int opcion;
        do {
            System.out.println("\n=== GESTIÓN DE PRODUCTOS ===");
            System.out.println("1. Listar productos");
            System.out.println("2. Crear producto");
            System.out.println("3. Editar producto");
            System.out.println("4. Eliminar producto (Baja lógica)");
            System.out.println("0. Volver");
            System.out.print("Seleccione: ");
            opcion = leerEntero();

            switch (opcion) {
                case 1 -> productoService.listar().forEach(System.out::println);
                case 2 -> {
                    System.out.print("Nombre del producto: ");
                    String nombre = scanner.nextLine();
                    System.out.print("Precio: ");
                    double precio = leerDouble();
                    System.out.print("Stock inicial: ");
                    int stock = leerEntero();
                    System.out.print("Descripción: ");
                    String desc = scanner.nextLine();
                    System.out.print("ID de Categoría asociada: ");
                    Long catId = (long) leerEntero();

                    Categoria cat = new Categoria();
                    cat.setId(catId);

                    productoService.crear(new Producto(nombre, precio, desc, stock, "url_imagen", true, cat));
                }
                case 3 -> {
                    System.out.print("ID del producto a editar: ");
                    Long id = (long) leerEntero();
                    System.out.print("Nuevo Nombre: ");
                    String nombre = scanner.nextLine();
                    System.out.print("Nuevo Precio: ");
                    double precio = leerDouble();
                    System.out.print("Nuevo Stock: ");
                    int stock = leerEntero();
                    System.out.print("Nuevo ID de Categoría: ");
                    Long catId = (long) leerEntero();

                    productoService.editar(id, nombre, precio, stock, catId);
                }
                case 4 -> {
                    System.out.print("ID del producto a eliminar: ");
                    Long id = (long) leerEntero();
                    productoService.eliminarLogico(id);
                }
            }
        } while (opcion != 0);
    }

    private static void menuUsuarios() {
        int opcion;
        do {
            System.out.println("\n=== GESTIÓN DE USUARIOS ===");
            System.out.println("1. Listar usuarios");
            System.out.println("2. Crear usuario");
            System.out.println("3. Editar usuario");
            System.out.println("4. Eliminar usuario (Baja lógica)");
            System.out.println("0. Volver");
            System.out.print("Seleccione: ");
            opcion = leerEntero();

            switch (opcion) {
                case 1 -> usuarioService.listar().forEach(System.out::println);
                case 2 -> {
                    System.out.print("Nombre: "); String n = scanner.nextLine();
                    System.out.print("Apellido: "); String a = scanner.nextLine();
                    System.out.print("Mail: "); String m = scanner.nextLine();
                    System.out.print("Celular: "); String c = scanner.nextLine();
                    System.out.print("Contraseña: "); String pass = scanner.nextLine();
                    System.out.println("Seleccione Rol (1. ADMIN, 2. USUARIO): ");
                    int rOp = leerEntero();
                    Rol rol = (rOp == 1) ? Rol.ADMIN : Rol.USUARIO;

                    usuarioService.crear(new Usuario(n, a, m, c, pass, rol));
                }
                case 3 -> {
                    System.out.print("ID del usuario a editar: ");
                    Long id = (long) leerEntero();
                    System.out.print("Nuevo Nombre: "); String n = scanner.nextLine();
                    System.out.print("Nuevo Apellido: "); String a = scanner.nextLine();
                    System.out.print("Nuevo Celular: "); String c = scanner.nextLine();
                    usuarioService.editar(id, n, a, c);
                }
                case 4 -> {
                    System.out.print("ID del usuario a eliminar: ");
                    Long id = (long) leerEntero();
                    usuarioService.eliminarLogico(id);
                }
            }
        } while (opcion != 0);
    }

    private static void menuPedidos() {
        int opcion;
        do {
            System.out.println("\n=== GESTIÓN DE PEDIDOS ===");
            System.out.println("1. Listar pedidos");
            System.out.println("2. Crear nuevo pedido");
            System.out.println("3. Actualizar estado de un pedido");
            System.out.println("4. Eliminar pedido (Baja lógica)");
            System.out.println("0. Volver");
            System.out.print("Seleccione: ");
            opcion = leerEntero();

            switch (opcion) {
                case 1 -> pedidoService.listarPedidos().forEach(System.out::println);
                case 2 -> {
                    try {
                        Pedido nuevoPedido = new Pedido();
                        System.out.print("Ingrese ID del Usuario que realiza la compra: ");
                        Long usrId = (long) leerEntero();

                        Usuario u = new Usuario();
                        u.setId(usrId);
                        nuevoPedido.setUsuario(u);

                        System.out.println("Seleccione Forma de Pago (1. TARJETA, 2. TRANSFERENCIA, 3. EFECTIVO): ");
                        int fOp = leerEntero();
                        FormaPago fp = (fOp == 1) ? FormaPago.TARJETA : (fOp == 2) ? FormaPago.TRANSFERENCIA : FormaPago.EFECTIVO;
                        nuevoPedido.setFormaPago(fp);

                        boolean cargarMas = true;
                        while (cargarMas) {
                            System.out.print("Ingrese ID del Producto a agregar: ");
                            Long prodId = (long) leerEntero();
                            System.out.print("Cantidad: ");
                            int cant = leerEntero();
                            System.out.print("Precio Unitario acordado: ");
                            double precio = leerDouble();

                            Producto p = new Producto();
                            p.setId(prodId);
                            p.setPrecio(precio);
                            p.setStock(1000);
                            p.setNombre("Producto ID: " + prodId);

                            nuevoPedido.addDetallePedido(cant, precio, p);

                            System.out.print("¿Desea agregar otro producto al pedido? (S/N): ");
                            String r = scanner.nextLine();
                            if (!r.equalsIgnoreCase("S")) {
                                cargarMas = false;
                            }
                        }

                        pedidoService.crearPedido(nuevoPedido);

                    } catch (StockInvalido e) {
                        System.out.println(e.getMessage());
                        System.out.println("Creación cancelada: El pedido no se guardó.");
                    }
                }
                case 3 -> {
                    System.out.print("ID del pedido a actualizar: ");
                    Long id = (long) leerEntero();
                    System.out.println("Seleccione nuevo Estado (1. PENDIENTE, 2. CONFIRMADO, 3. TERMINADO, 4. CANCELADO): ");
                    int estOp = leerEntero();
                    Estado est = (estOp == 1) ? Estado.PENDIENTE : (estOp == 2) ? Estado.CONFIRMADO : (estOp == 3) ? Estado.TERMINADO : Estado.CANCELADO;

                    pedidoService.actualizarEstado(id, est);
                }
                case 4 -> {
                    System.out.print("ID del pedido a archivar: ");
                    Long id = (long) leerEntero();
                    pedidoService.eliminarLogico(id);
                }
            }
        } while (opcion != 0);
    }

    private static int leerEntero() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Entrada inválida. Ingrese un número entero: ");
            }
        }
    }

    private static double leerDouble() {
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Entrada inválida. Ingrese un número decimal: ");
            }
        }
    }
}