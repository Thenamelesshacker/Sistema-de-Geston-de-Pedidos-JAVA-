package sistemagestionpedidos;

public class Modulo1 {

    private static final int W_COD = 10, W_PROD = 28, W_CLI = 30;

    public static void modulo1Catalogo() {
        int op;
        do {
            System.out.println("\n--- MÓDULO 1: CATÁLOGO Y REGISTROS BASE (DANNA MENDOZA) ---");
            System.out.println("1. Registrar producto\n2. Listar productos\n3. Buscar producto por código\n4. Actualizar producto");
            System.out.println("5. Registrar cliente\n6. Listar clientes\n7. Actualizar cliente\n8. Volver al menú principal");
            op = SistemaGestionPedidos.leerEnteroEnRango("Elija una opción (1-8): ", 1, 8);
            switch (op) {
                case 1 -> registrarProducto();
                case 2 -> listarProductos();
                case 3 -> buscarProductoPorCodigo();
                case 4 -> actualizarProducto();
                case 5 -> registrarClienteBase();
                case 6 -> listarClientes();
                case 7 -> actualizarCliente();
                case 8 -> System.out.println("Regresando al menú principal...");
            }
        } while (op != 8);
    }

    public static String normalizarTexto(String t) {
        return t == null ? "" : t.replace('\u00A0', ' ').strip().replaceAll("\\s+", " ");
    }

    public static String normalizarCodigo(String c) { return normalizarTexto(c).toUpperCase(); }
    public static String normalizarDni(String d) { return d == null ? "" : d.replace('\u00A0', ' ').strip(); }
    public static boolean esDniValido(String d) { return d != null && d.matches("\\d{8}"); }
    public static String normalizarTelefono(String t) { return t == null ? "" : t.replaceAll("[\\s\\u00A0\\-()]", ""); }
    public static boolean esTelefonoValido(String t) { return t != null && t.matches("\\d{7,9}"); }

    public static String ajustarTexto(String t, int ancho) {
        String s = t == null ? "" : t;
        if (s.length() <= ancho) return s;
        return ancho <= 3 ? s.substring(0, Math.max(ancho, 0)) : s.substring(0, ancho - 3) + "...";
    }

    private static String leerValidado(String prompt, String error, java.util.function.Predicate<String> ok, java.util.function.UnaryOperator<String> norm) {
        while (true) {
            String val = norm.apply(SistemaGestionPedidos.leerTextoNoVacio(prompt));
            if (ok.test(val)) return val;
            System.out.println("[ERROR] " + error);
        }
    }

    public static String leerTextoNormalizado(String m) {
        return leerValidado(m, "El valor no puede estar vacío.", s -> !s.isEmpty(), Modulo1::normalizarTexto);
    }

    public static String leerCodigoProducto(String m) {
        return leerValidado(m, "Código inválido o con espacios.", s -> !s.isEmpty() && !s.contains(" "), Modulo1::normalizarCodigo);
    }

    public static String leerDniValido(String m) {
        return leerValidado(m, "DNI inválido. Debe tener 8 dígitos.", Modulo1::esDniValido, Modulo1::normalizarDni);
    }

    public static String leerTelefonoValido(String m) {
        return leerValidado(m, "Teléfono inválido. Debe tener de 7 a 9 dígitos.", Modulo1::esTelefonoValido, Modulo1::normalizarTelefono);
    }

    public static void registrarProducto() {
        if (SistemaGestionPedidos.totalProductos >= SistemaGestionPedidos.catalogo.length) {
            System.out.println("[AVISO] Catálogo lleno.");
            SistemaGestionPedidos.registrarLog("MODULO_1", "Catálogo lleno al registrar producto.");
            return;
        }
        String cod = leerCodigoProducto("Código del producto (ej. P004): ");
        if (buscarIndiceProducto(cod) != -1) {
            System.out.println("[ERROR] Código duplicado: " + cod);
            SistemaGestionPedidos.registrarLog("MODULO_1", "Código duplicado: " + cod);
            return;
        }
        String nom = leerTextoNormalizado("Nombre del producto: ");
        double pre = SistemaGestionPedidos.leerDecimalPositivo("Precio unitario (S/): ");
        int sto = SistemaGestionPedidos.leerEnteroEnRango("Stock inicial (0-100000): ", 0, 100000);
        SistemaGestionPedidos.catalogo[SistemaGestionPedidos.totalProductos++] = new SistemaGestionPedidos.Producto(cod, nom, pre, sto);
        System.out.println("[OK] Producto registrado correctamente.");
        SistemaGestionPedidos.registrarLog("MODULO_1", "Producto registrado: " + cod + " - " + nom);
    }

    public static void listarProductos() {
        if (SistemaGestionPedidos.totalProductos == 0) {
            System.out.println("[AVISO] No hay productos registrados.");
            return;
        }
        String fmt = "%-" + W_COD + "s %-" + W_PROD + "s %10s %8s %10s%n";
        String sep = "-".repeat(W_COD + W_PROD + 32);
        System.out.printf("%n%s%n" + fmt + "%s%n", sep, "CÓDIGO", "NOMBRE", "PRECIO", "STOCK", "VENDIDOS", sep);
        int n = 0;
        for (int i = 0; i < SistemaGestionPedidos.totalProductos; i++) {
            SistemaGestionPedidos.Producto p = SistemaGestionPedidos.catalogo[i];
            if (p != null) {
                System.out.printf(fmt, ajustarTexto(p.getCodigo(), W_COD), ajustarTexto(p.getNombre(), W_PROD),
                        String.format("%.2f", p.getPrecio()), p.getStock(), p.getUnidadesVendidas());
                n++;
            }
        }
        System.out.println(sep + "\nTotal de productos: " + n);
    }

    public static void buscarProductoPorCodigo() {
        int idx = buscarIndiceProducto(SistemaGestionPedidos.leerTextoNoVacio("Código a buscar: "));
        if (idx == -1) { System.out.println("[AVISO] Producto no encontrado."); return; }
        SistemaGestionPedidos.Producto p = SistemaGestionPedidos.catalogo[idx];
        System.out.printf("%nProducto encontrado:%n  Código : %s%n  Nombre : %s%n  Precio : S/ %.2f%n  Stock  : %d%n",
                p.getCodigo(), p.getNombre(), p.getPrecio(), p.getStock());
    }

    public static void actualizarProducto() {
        int idx = buscarIndiceProducto(SistemaGestionPedidos.leerTextoNoVacio("Código del producto a actualizar: "));
        if (idx == -1) { System.out.println("[AVISO] Producto no encontrado."); return; }
        SistemaGestionPedidos.Producto p = SistemaGestionPedidos.catalogo[idx];
        System.out.println("(Presione Enter para mantener el valor actual)");
        int cambios = 0, errores = 0;
        StringBuilder det = new StringBuilder();

        String nom = normalizarTexto(SistemaGestionPedidos.leerTexto("Nombre [" + p.getNombre() + "]: "));
        if (!nom.isEmpty()) {
            if (nom.equals(p.getNombre())) System.out.println("[AVISO] Sin cambios en nombre.");
            else { p.setNombre(nom); cambios++; det.append("nombre "); }
        }
        String tPre = normalizarTexto(SistemaGestionPedidos.leerTexto("Precio [" + String.format("%.2f", p.getPrecio()) + "]: ")).replace(",", ".");
        if (!tPre.isEmpty()) {
            try {
                double pre = Double.parseDouble(tPre);
                if (Double.isNaN(pre) || Double.isInfinite(pre) || pre <= 0) { System.out.println("[ERROR] Precio inválido."); errores++; }
                else if (Math.abs(pre - p.getPrecio()) < 1e-9) System.out.println("[AVISO] Sin cambios en precio.");
                else { p.setPrecio(pre); cambios++; det.append("precio "); }
            } catch (NumberFormatException e) { System.out.println("[ERROR] Precio no válido."); errores++; }
        }
        String tSto = normalizarTexto(SistemaGestionPedidos.leerTexto("Stock [" + p.getStock() + "]: "));
        if (!tSto.isEmpty()) {
            try {
                int sto = Integer.parseInt(tSto);
                if (sto < 0 || sto > 100000) { System.out.println("[ERROR] Stock fuera de rango (0-100000)."); errores++; }
                else if (sto == p.getStock()) System.out.println("[AVISO] Sin cambios en stock.");
                else { p.setStock(sto); cambios++; det.append("stock "); }
            } catch (NumberFormatException e) { System.out.println("[ERROR] Stock no válido."); errores++; }
        }
        resumenCambio("producto", p.getCodigo(), cambios, errores, det.toString().trim());
    }

    public static int buscarIndiceProducto(String codigo) {
        String b = normalizarCodigo(codigo);
        if (b.isEmpty()) return -1;
        for (int i = 0; i < SistemaGestionPedidos.totalProductos; i++) {
            SistemaGestionPedidos.Producto p = SistemaGestionPedidos.catalogo[i];
            if (p != null && p.getCodigo() != null && normalizarCodigo(p.getCodigo()).equals(b)) return i;
        }
        return -1;
    }

    public static void registrarClienteBase() {
        if (SistemaGestionPedidos.totalClientes >= SistemaGestionPedidos.clientes.length) {
            System.out.println("[AVISO] Registro de clientes lleno.");
            SistemaGestionPedidos.registrarLog("MODULO_1", "Registro de clientes lleno.");
            return;
        }
        String dni = leerDniValido("DNI del cliente (8 dígitos): ");
        if (existeClientePorDni(dni)) {
            System.out.println("[ERROR] DNI ya registrado: " + dni);
            SistemaGestionPedidos.registrarLog("MODULO_1", "DNI duplicado: " + dni);
            return;
        }
        String nom = leerTextoNormalizado("Nombre completo: ");
        String tel = leerTelefonoValido("Teléfono (7 a 9 dígitos): ");
        SistemaGestionPedidos.clientes[SistemaGestionPedidos.totalClientes++] = new SistemaGestionPedidos.Cliente(dni, nom, tel);
        System.out.println("[OK] Cliente registrado correctamente.");
        SistemaGestionPedidos.registrarLog("MODULO_1", "Cliente registrado: DNI " + dni + " - " + nom);
    }

    public static void listarClientes() {
        if (SistemaGestionPedidos.totalClientes == 0) {
            System.out.println("[AVISO] No hay clientes registrados.");
            return;
        }
        String fmt = "%-10s %-" + W_CLI + "s %-12s%n";
        String sep = "-".repeat(10 + W_CLI + 14);
        System.out.printf("%n%s%n" + fmt + "%s%n", sep, "DNI", "NOMBRE", "TELÉFONO", sep);
        int n = 0;
        for (int i = 0; i < SistemaGestionPedidos.totalClientes; i++) {
            SistemaGestionPedidos.Cliente c = SistemaGestionPedidos.clientes[i];
            if (c != null) {
                System.out.printf(fmt, ajustarTexto(c.getDni(), 10), ajustarTexto(c.getNombre(), W_CLI), ajustarTexto(c.getTelefono(), 12));
                n++;
            }
        }
        System.out.println(sep + "\nTotal de clientes: " + n);
    }

    public static void actualizarCliente() {
        String dni = normalizarDni(SistemaGestionPedidos.leerTextoNoVacio("DNI del cliente a actualizar: "));
        if (!esDniValido(dni)) { System.out.println("[ERROR] DNI inválido (8 dígitos)."); return; }
        int idx = buscarIndiceCliente(dni);
        if (idx == -1) { System.out.println("[AVISO] Cliente no encontrado."); return; }
        SistemaGestionPedidos.Cliente act = SistemaGestionPedidos.clientes[idx];
        System.out.println("(Presione Enter para mantener el valor actual)");

        String nom = act.getNombre(), tel = act.getTelefono();
        int cambios = 0, errores = 0;
        StringBuilder det = new StringBuilder();

        String nNom = normalizarTexto(SistemaGestionPedidos.leerTexto("Nombre [" + act.getNombre() + "]: "));
        if (!nNom.isEmpty()) {
            if (nNom.equals(act.getNombre())) System.out.println("[AVISO] Sin cambios en nombre.");
            else { nom = nNom; cambios++; det.append("nombre "); }
        }
        String nTel = normalizarTelefono(SistemaGestionPedidos.leerTexto("Teléfono [" + act.getTelefono() + "]: "));
        if (!nTel.isEmpty()) {
            if (!esTelefonoValido(nTel)) { System.out.println("[ERROR] Teléfono inválido (7 a 9 dígitos)."); errores++; }
            else if (nTel.equals(act.getTelefono())) System.out.println("[AVISO] Sin cambios en teléfono.");
            else { tel = nTel; cambios++; det.append("telefono "); }
        }
        if (cambios > 0) SistemaGestionPedidos.clientes[idx] = new SistemaGestionPedidos.Cliente(act.getDni(), nom, tel);
        resumenCambio("cliente", "DNI " + act.getDni(), cambios, errores, det.toString().trim());
    }

    private static void resumenCambio(String ent, String id, int cambios, int errores, String det) {
        if (cambios > 0) {
            System.out.printf("[OK] %s%s actualizado (%d cambio(s)).%n", Character.toUpperCase(ent.charAt(0)), ent.substring(1), cambios);
            if (errores > 0) System.out.println("[AVISO] " + errores + " dato(s) inválido(s) no se actualizaron.");
            SistemaGestionPedidos.registrarLog("MODULO_1", ent + " actualizado: " + id + " [" + det + "]");
        } else if (errores > 0) {
            System.out.println("[ERROR] No se actualizó el " + ent + " por datos inválidos.");
            SistemaGestionPedidos.registrarLog("MODULO_1", "Actualización fallida (" + ent + "): " + id);
        } else {
            System.out.println("[AVISO] No se realizaron cambios en el " + ent + ".");
        }
    }

    public static int buscarIndiceCliente(String dni) {
        String b = normalizarDni(dni);
        if (b.isEmpty()) return -1;
        for (int i = 0; i < SistemaGestionPedidos.totalClientes; i++) {
            SistemaGestionPedidos.Cliente c = SistemaGestionPedidos.clientes[i];
            if (c != null && c.getDni() != null && normalizarDni(c.getDni()).equals(b)) return i;
        }
        return -1;
    }

    public static boolean existeClientePorDni(String dni) { return buscarIndiceCliente(dni) != -1; }
}
