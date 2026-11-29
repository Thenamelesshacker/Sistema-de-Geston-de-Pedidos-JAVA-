package sistemagestionpedidos;

import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import sistemagestionpedidos.SistemaGestionPedidos.Cliente;
import sistemagestionpedidos.SistemaGestionPedidos.Producto;

public class MiniInterfaz extends JFrame {

    private static final Color FONDO = new Color(244, 246, 249);
    private static final Color BLANCO = Color.WHITE;
    private static final Color BORDE = new Color(218, 224, 232);
    private static final Color OSCURO = new Color(17, 24, 39);
    private static final Color AZUL = new Color(37, 99, 235);
    private static final Color VERDE = new Color(21, 128, 61);
    private static final Color GRIS_TEXTO = new Color(107, 114, 128);

    private final CardLayout layout = new CardLayout();
    private final JPanel vistas = new JPanel(layout);

    private DefaultTableModel modeloProd;
    private DefaultTableModel modeloCli;
    private DefaultTableModel modeloBusq;
    private DefaultTableModel modeloVentas;
    private JTextArea areaBoleta;
    private JTextArea areaLog;
    private JLabel lblEstado;

    public static void main(String[] args) {
        if (SistemaGestionPedidos.totalProductos == 0 && SistemaGestionPedidos.totalClientes == 0) {
            SistemaGestionPedidos.cargarDatosEjemplo();
        }
        SwingUtilities.invokeLater(() -> new MiniInterfaz().setVisible(true));
    }

    public MiniInterfaz() {
        setTitle("Minimarket — Mini Interfaz de Gestión");
        setSize(980, 600);
        setMinimumSize(new Dimension(860, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(FONDO);

        add(crearHeader(), BorderLayout.NORTH);
        add(crearSidebar(), BorderLayout.WEST);

        vistas.setBackground(FONDO);
        vistas.setBorder(new EmptyBorder(16, 16, 16, 16));
        vistas.add(vistaCatalogo(), "CATALOGO");
        vistas.add(vistaBusquedas(), "BUSQUEDAS");
        vistas.add(vistaVentas(), "VENTAS");
        vistas.add(vistaReportes(), "REPORTES");

        add(vistas, BorderLayout.CENTER);
        refrescar();
    }

    private JPanel crearHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(OSCURO);
        p.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel("MINIMARKET  •  Panel Rápido");
        title.setForeground(BLANCO);
        title.setFont(new Font("SansSerif", Font.BOLD, 15));

        lblEstado = new JLabel();
        lblEstado.setForeground(new Color(209, 213, 219));
        lblEstado.setFont(new Font("SansSerif", Font.PLAIN, 12));

        p.add(title, BorderLayout.WEST);
        p.add(lblEstado, BorderLayout.EAST);
        return p;
    }

    private JPanel crearSidebar() {
        JPanel nav = new JPanel();
        nav.setPreferredSize(new Dimension(195, 0));
        nav.setBackground(BLANCO);
        nav.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BORDE),
                new EmptyBorder(16, 12, 16, 12)
        ));
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));

        nav.add(botonNav("Catálogo / Clientes", "CATALOGO"));
        nav.add(Box.createVerticalStrut(8));
        nav.add(botonNav("Búsquedas", "BUSQUEDAS"));
        nav.add(Box.createVerticalStrut(8));
        nav.add(botonNav("Venta Rápida", "VENTAS"));
        nav.add(Box.createVerticalStrut(8));
        nav.add(botonNav("Reportes / Log", "REPORTES"));
        nav.add(Box.createVerticalGlue());

        JButton btnCerrar = new JButton("Cerrar Ventana");
        btnCerrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnCerrar.setBackground(new Color(254, 242, 242));
        btnCerrar.setForeground(new Color(185, 28, 28));
        btnCerrar.setFocusPainted(false);
        btnCerrar.setBorder(new LineBorder(new Color(254, 202, 202)));
        btnCerrar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCerrar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCerrar.addActionListener(e -> dispose());
        nav.add(btnCerrar);

        return nav;
    }

    private JButton botonNav(String texto, String destino) {
        JButton b = new JButton(texto);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBackground(BLANCO);
        b.setForeground(OSCURO);
        b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(new LineBorder(BORDE), new EmptyBorder(7, 10, 7, 10)));
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addActionListener(e -> {
            refrescar();
            layout.show(vistas, destino);
        });
        return b;
    }

    private JPanel vistaCatalogo() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 12));

        JPanel pProd = tarjeta();
        pProd.setLayout(new BorderLayout(10, 10));

        JPanel formP = new JPanel(new GridLayout(2, 5, 8, 5));
        formP.setBackground(BLANCO);
        JTextField txtCod = campo();
        JTextField txtNom = campo();
        JTextField txtPre = campo();
        JTextField txtSto = campo();
        JButton btnAddP = boton("Agregar", AZUL);

        formP.add(etiqueta("Código"));
        formP.add(etiqueta("Nombre"));
        formP.add(etiqueta("Precio S/"));
        formP.add(etiqueta("Stock"));
        formP.add(new JLabel());
        formP.add(txtCod);
        formP.add(txtNom);
        formP.add(txtPre);
        formP.add(txtSto);
        formP.add(btnAddP);

        modeloProd = new DefaultTableModel(new String[]{"Código", "Nombre", "Precio", "Stock", "Vendidos"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        btnAddP.addActionListener(e -> {
            try {
                String cod = Modulo1.normalizarCodigo(txtCod.getText());
                String nom = Modulo1.normalizarTexto(txtNom.getText());
                double pre = Double.parseDouble(txtPre.getText().trim().replace(",", "."));
                int sto = Integer.parseInt(txtSto.getText().trim());

                if (cod.isEmpty() || cod.contains(" ") || nom.isEmpty() || pre <= 0 || sto < 0 || sto > 100000) {
                    aviso("Datos inválidos para el producto.");
                    return;
                }
                if (Modulo1.buscarIndiceProducto(cod) != -1) {
                    aviso("Ya existe un producto con código " + cod + ".");
                    return;
                }
                if (SistemaGestionPedidos.totalProductos >= SistemaGestionPedidos.catalogo.length) {
                    aviso("Catálogo lleno.");
                    return;
                }
                SistemaGestionPedidos.catalogo[SistemaGestionPedidos.totalProductos++] = new Producto(cod, nom, pre, sto);
                SistemaGestionPedidos.registrarLog("GUI", "Producto registrado: " + cod);
                txtCod.setText("");
                txtNom.setText("");
                txtPre.setText("");
                txtSto.setText("");
                refrescar();
            } catch (NumberFormatException ex) {
                aviso("Revise precio y stock.");
            }
        });

        pProd.add(formP, BorderLayout.NORTH);
        pProd.add(new JScrollPane(tabla(modeloProd)), BorderLayout.CENTER);

        JPanel pCli = tarjeta();
        pCli.setLayout(new BorderLayout(10, 10));

        JPanel formC = new JPanel(new GridLayout(2, 4, 8, 5));
        formC.setBackground(BLANCO);
        JTextField txtDni = campo();
        JTextField txtCNom = campo();
        JTextField txtTel = campo();
        JButton btnAddC = boton("Registrar", AZUL);

        formC.add(etiqueta("DNI (8 dígitos)"));
        formC.add(etiqueta("Nombre"));
        formC.add(etiqueta("Teléfono"));
        formC.add(new JLabel());
        formC.add(txtDni);
        formC.add(txtCNom);
        formC.add(txtTel);
        formC.add(btnAddC);

        modeloCli = new DefaultTableModel(new String[]{"DNI", "Nombre", "Teléfono"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        btnAddC.addActionListener(e -> {
            String dni = Modulo1.normalizarDni(txtDni.getText());
            String nom = Modulo1.normalizarTexto(txtCNom.getText());
            String tel = Modulo1.normalizarTelefono(txtTel.getText());

            if (!Modulo1.esDniValido(dni) || nom.isEmpty() || !Modulo1.esTelefonoValido(tel)) {
                aviso("DNI (8 dígitos), nombre o teléfono (7-9 dígitos) inválido.");
                return;
            }
            if (Modulo1.existeClientePorDni(dni)) {
                aviso("DNI ya registrado.");
                return;
            }
            if (SistemaGestionPedidos.totalClientes >= SistemaGestionPedidos.clientes.length) {
                aviso("Registro de clientes lleno.");
                return;
            }
            SistemaGestionPedidos.clientes[SistemaGestionPedidos.totalClientes++] = new Cliente(dni, nom, tel);
            SistemaGestionPedidos.registrarLog("GUI", "Cliente registrado: " + dni);
            txtDni.setText("");
            txtCNom.setText("");
            txtTel.setText("");
            refrescar();
        });

        pCli.add(formC, BorderLayout.NORTH);
        pCli.add(new JScrollPane(tabla(modeloCli)), BorderLayout.CENTER);

        tabs.addTab("Productos", pProd);
        tabs.addTab("Clientes", pCli);

        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setBackground(FONDO);
        wrap.add(titulo("Catálogo y Clientes", "Alta y consulta sincronizada con el Módulo 1"), BorderLayout.NORTH);
        wrap.add(tabs, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel vistaBusquedas() {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setBackground(FONDO);
        wrap.add(titulo("Búsquedas y Filtros", "Consultas rápidas sobre el inventario actual"), BorderLayout.NORTH);

        JPanel card = tarjeta();
        card.setLayout(new BorderLayout(10, 10));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        bar.setBackground(BLANCO);
        JTextField txtQ = campo();
        txtQ.setColumns(18);
        JButton btnB = boton("Buscar", AZUL);
        JButton btnS = boton("Stock <= 15", new Color(217, 119, 6));

        bar.add(etiqueta("Texto/Código:"));
        bar.add(txtQ);
        bar.add(btnB);
        bar.add(btnS);

        modeloBusq = new DefaultTableModel(new String[]{"Código", "Nombre", "Precio", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        btnB.addActionListener(e -> llenarBusqueda(Modulo2.buscarPorTexto(inventario(), txtQ.getText())));
        btnS.addActionListener(e -> llenarBusqueda(Modulo2.filtrarStockBajo(inventario(), 15)));

        card.add(bar, BorderLayout.NORTH);
        card.add(new JScrollPane(tabla(modeloBusq)), BorderLayout.CENTER);
        wrap.add(card, BorderLayout.CENTER);
        return wrap;
    }

    private void llenarBusqueda(List<Producto> lista) {
        modeloBusq.setRowCount(0);
        for (Producto p : lista) {
            modeloBusq.addRow(new Object[]{p.getCodigo(), p.getNombre(), String.format(Locale.US, "%.2f", p.getPrecio()), p.getStock()});
        }
    }

    private JPanel vistaVentas() {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setBackground(FONDO);
        wrap.add(titulo("Venta Rápida", "Descuenta stock, actualiza ventas y muestra boleta"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 12, 0));
        grid.setBackground(FONDO);

        JPanel form = tarjeta();
        form.setLayout(new GridLayout(6, 2, 8, 10));
        JTextField txtCod = campo();
        txtCod.setText("P001");
        JTextField txtCant = campo();
        txtCant.setText("1");
        JTextField txtDesc = campo();
        txtDesc.setText("0.00");
        JComboBox<String> cmbDia = new JComboBox<>(new String[]{"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"});
        JComboBox<String> cmbTur = new JComboBox<>(new String[]{"Mañana", "Tarde", "Noche"});
        JButton btnVend = boton("Cobrar", VERDE);

        form.add(etiqueta("Código:"));
        form.add(txtCod);
        form.add(etiqueta("Cantidad:"));
        form.add(txtCant);
        form.add(etiqueta("Descuento S/:"));
        form.add(txtDesc);
        form.add(etiqueta("Día:"));
        form.add(cmbDia);
        form.add(etiqueta("Turno:"));
        form.add(cmbTur);
        form.add(new JLabel());
        form.add(btnVend);

        areaBoleta = new JTextArea("Boleta lista para emitir...");
        areaBoleta.setEditable(false);
        areaBoleta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaBoleta.setBackground(new Color(248, 250, 252));
        areaBoleta.setBorder(new EmptyBorder(10, 10, 10, 10));

        btnVend.addActionListener(e -> {
            try {
                int idx = Modulo1.buscarIndiceProducto(txtCod.getText());
                if (idx == -1) {
                    aviso("Producto no encontrado.");
                    return;
                }
                Producto p = SistemaGestionPedidos.catalogo[idx];
                int cant = Integer.parseInt(txtCant.getText().trim());
                double desc = Double.parseDouble(txtDesc.getText().trim().replace(",", "."));
                double sub = Math.round(p.getPrecio() * cant * 100.0) / 100.0;
                double tot = Math.round((sub - desc) * 100.0) / 100.0;

                if (cant <= 0 || cant > p.getStock() || desc < 0 || tot < 0) {
                    aviso("Verifique stock disponible (" + p.getStock() + ") y montos.");
                    return;
                }
                p.setStock(p.getStock() - cant);
                p.setUnidadesVendidas(p.getUnidadesVendidas() + cant);
                SistemaGestionPedidos.matrizVentas[cmbDia.getSelectedIndex()][cmbTur.getSelectedIndex()] += tot;

                double grav = Math.round((tot / 1.18) * 100.0) / 100.0;
                double igv = Math.round((tot - grav) * 100.0) / 100.0;

                areaBoleta.setText(String.format(Locale.US,
                        "====================================\n"
                        + "        MINIMARKET - BOLETA         \n"
                        + "====================================\n"
                        + "Fecha : %s\n"
                        + "Item  : %s (%s)\n"
                        + "Cant. : %d x S/ %.2f\n"
                        + "------------------------------------\n"
                        + "SUBTOTAL : S/ %7.2f\n"
                        + "DESC.    : S/ %7.2f\n"
                        + "GRAVADA  : S/ %7.2f\n"
                        + "IGV 18%%  : S/ %7.2f\n"
                        + "TOTAL    : S/ %7.2f\n"
                        + "====================================\n",
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                        p.getNombre(), p.getCodigo(), cant, p.getPrecio(), sub, desc, grav, igv, tot));

                SistemaGestionPedidos.registrarLog("GUI", "Venta " + cant + "x " + p.getCodigo() + " = S/ " + tot);
                refrescar();
            } catch (NumberFormatException ex) {
                aviso("Cantidad o descuento inválido.");
            }
        });

        grid.add(form);
        grid.add(new JScrollPane(areaBoleta));
        wrap.add(grid, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel vistaReportes() {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setBackground(FONDO);
        wrap.add(titulo("Reportes y Bitácora", "Consolidado semanal y registro de eventos"), BorderLayout.NORTH);

        JPanel split = new JPanel(new GridLayout(2, 1, 0, 10));
        split.setBackground(FONDO);

        JPanel cMat = tarjeta();
        cMat.setLayout(new BorderLayout(0, 6));
        cMat.add(etiqueta("Ventas por día y turno (S/)"), BorderLayout.NORTH);
        modeloVentas = new DefaultTableModel(new String[]{"Día", "Mañana", "Tarde", "Noche", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        cMat.add(new JScrollPane(tabla(modeloVentas)), BorderLayout.CENTER);

        JPanel cLog = tarjeta();
        cLog.setLayout(new BorderLayout(0, 6));
        cLog.add(etiqueta("Bitácora"), BorderLayout.NORTH);
        areaLog = new JTextArea();
        areaLog.setEditable(false);
        areaLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        cLog.add(new JScrollPane(areaLog), BorderLayout.CENTER);

        split.add(cMat);
        split.add(cLog);
        wrap.add(split, BorderLayout.CENTER);
        return wrap;
    }

    private List<Producto> inventario() {
        int lim = Math.min(SistemaGestionPedidos.totalProductos, SistemaGestionPedidos.catalogo.length);
        return Arrays.asList(Arrays.copyOf(SistemaGestionPedidos.catalogo, lim));
    }

    private void refrescar() {
        lblEstado.setText("Productos: " + SistemaGestionPedidos.totalProductos + "  |  Clientes: " + SistemaGestionPedidos.totalClientes);

        modeloProd.setRowCount(0);
        for (int i = 0; i < SistemaGestionPedidos.totalProductos; i++) {
            Producto p = SistemaGestionPedidos.catalogo[i];
            if (p != null) {
                modeloProd.addRow(new Object[]{p.getCodigo(), p.getNombre(), String.format(Locale.US, "%.2f", p.getPrecio()), p.getStock(), p.getUnidadesVendidas()});
            }
        }

        modeloCli.setRowCount(0);
        for (int i = 0; i < SistemaGestionPedidos.totalClientes; i++) {
            Cliente c = SistemaGestionPedidos.clientes[i];
            if (c != null) {
                modeloCli.addRow(new Object[]{c.getDni(), c.getNombre(), c.getTelefono()});
            }
        }

        modeloVentas.setRowCount(0);
        String[] dias = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
        for (int i = 0; i < dias.length; i++) {
            double m = SistemaGestionPedidos.matrizVentas[i][0];
            double t = SistemaGestionPedidos.matrizVentas[i][1];
            double n = SistemaGestionPedidos.matrizVentas[i][2];
            modeloVentas.addRow(new Object[]{dias[i], String.format(Locale.US, "%.2f", m), String.format(Locale.US, "%.2f", t), String.format(Locale.US, "%.2f", n), String.format(Locale.US, "%.2f", m + t + n)});
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SistemaGestionPedidos.totalLogs; i++) {
            if (SistemaGestionPedidos.bitacora[i] != null) {
                sb.append(String.format("%03d. %s%n", i + 1, SistemaGestionPedidos.bitacora[i]));
            }
        }
        areaLog.setText(sb.toString());
    }

    private void aviso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel tarjeta() {
        JPanel p = new JPanel();
        p.setBackground(BLANCO);
        p.setBorder(new CompoundBorder(new LineBorder(BORDE), new EmptyBorder(12, 12, 12, 12)));
        return p;
    }

    private JPanel titulo(String t, String s) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.setBackground(FONDO);
        JLabel l1 = new JLabel(t);
        l1.setFont(new Font("SansSerif", Font.BOLD, 18));
        l1.setForeground(OSCURO);
        JLabel l2 = new JLabel(s);
        l2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l2.setForeground(GRIS_TEXTO);
        p.add(l1);
        p.add(l2);
        return p;
    }

    private JLabel etiqueta(String txt) {
        JLabel l = new JLabel(txt);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(OSCURO);
        return l;
    }

    private JTextField campo() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tf.setBorder(new CompoundBorder(new LineBorder(BORDE), new EmptyBorder(5, 7, 5, 7)));
        return tf;
    }

    private JButton boton(String txt, Color bg) {
        JButton b = new JButton(txt);
        b.setBackground(bg);
        b.setForeground(BLANCO);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setBorder(new EmptyBorder(7, 12, 7, 12));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JTable tabla(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(26);
        t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        t.setGridColor(BORDE);
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        t.getTableHeader().setBackground(new Color(243, 244, 246));
        return t;
    }
}
