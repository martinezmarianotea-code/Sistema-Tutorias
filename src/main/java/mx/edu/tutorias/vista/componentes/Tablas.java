package mx.edu.tutorias.vista.componentes;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableRowSorter;
import mx.edu.tutorias.modelo.EstadoAsignacion;
import mx.edu.tutorias.modelo.EstadoSesion;
import mx.edu.tutorias.modelo.EstadoUsuario;

/** Creación y configuración uniforme de tablas. */
public final class Tablas {

    private Tablas() {
    }

    /** Crea una JTable configurada (ordenable, selección simple, anchos y renderizadores). */
    public static <T> JTable crear(ModeloTabla<T> modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFillsViewportHeight(true);
        tabla.setAutoCreateRowSorter(false);
        tabla.setRowSorter(new TableRowSorter<>(modelo));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultRenderer(Object.class, new RendererTexto());
        tabla.setDefaultRenderer(Integer.class, new RendererTexto());
        RendererEstado estado = new RendererEstado();
        tabla.setDefaultRenderer(EstadoAsignacion.class, estado);
        tabla.setDefaultRenderer(EstadoSesion.class, estado);
        tabla.setDefaultRenderer(EstadoUsuario.class, estado);
        tabla.setDefaultRenderer(Boolean.class, estado);
        for (int i = 0; i < modelo.getColumnCount(); i++) {
            TableColumn c = tabla.getColumnModel().getColumn(i);
            int ancho = modelo.getColumnas().get(i).ancho();
            if (ancho > 0) {
                c.setPreferredWidth(ancho);
            }
        }
        return tabla;
    }

    /** Envuelve la tabla en un JScrollPane con borde suave. */
    public static JScrollPane scroll(JTable tabla) {
        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        sp.getViewport().setBackground(Tema.SUPERFICIE);
        return sp;
    }

    /** Objeto del renglón seleccionado (convierte el índice visual al del modelo). */
    public static <T> Optional<T> seleccionado(JTable tabla, ModeloTabla<T> modelo) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return Optional.empty();
        }
        return Optional.of(modelo.get(tabla.convertRowIndexToModel(fila)));
    }

    /** Ejecuta la acción al hacer doble clic sobre un renglón. */
    public static <T> void alDobleClic(JTable tabla, ModeloTabla<T> modelo, Consumer<T> accion) {
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.rowAtPoint(e.getPoint()) >= 0) {
                    seleccionado(tabla, modelo).ifPresent(accion);
                }
            }
        });
    }

    /** Texto con margen interior y renglones alternados. */
    static class RendererTexto extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            super.getTableCellRendererComponent(t, v, sel, false, fila, col);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            if (!sel) {
                setBackground(fila % 2 == 0 ? Tema.SUPERFICIE : new Color(0xFAFBFD));
                setForeground(Tema.TEXTO);
            }
            setHorizontalAlignment(v instanceof Number ? SwingConstants.CENTER : SwingConstants.LEADING);
            setToolTipText(v != null && v.toString().length() > 40 ? v.toString() : null);
            return this;
        }
    }

    /** Muestra estados como etiqueta de color (tipo "pastilla"). */
    static class RendererEstado extends DefaultTableCellRenderer {

        private Color colorPastilla = Tema.NEUTRO;

        RendererEstado() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            String texto;
            if (v instanceof Boolean b) {
                texto = b ? "Sí" : "No";
                colorPastilla = b ? Tema.PELIGRO : Tema.NEUTRO;
            } else {
                texto = v == null ? "" : v.toString();
                colorPastilla = colorDe(v);
            }
            super.getTableCellRendererComponent(t, texto, sel, false, fila, col);
            setFont(getFont().deriveFont(java.awt.Font.BOLD, 11.5f));
            setForeground(colorPastilla);
            if (!sel) {
                setBackground(fila % 2 == 0 ? Tema.SUPERFICIE : new Color(0xFAFBFD));
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            if (getText() != null && !getText().isEmpty()) {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getFontMetrics(getFont()).stringWidth(getText()) + 20;
                int h = 20;
                int x = (getWidth() - w) / 2;
                int y = (getHeight() - h) / 2;
                g2.setColor(new Color(colorPastilla.getRed(), colorPastilla.getGreen(), colorPastilla.getBlue(), 28));
                g2.fillRoundRect(x, y, w, h, h, h);
            }
            g2.dispose();
            setOpaque(false);
            super.paintComponent(g);
            setOpaque(true);
        }

        static Color colorDe(Object v) {
            if (v == EstadoAsignacion.ACTIVA || v == EstadoSesion.REALIZADA || v == EstadoUsuario.ACTIVO) {
                return Tema.EXITO;
            }
            if (v == EstadoSesion.PENDIENTE) {
                return Tema.ADVERTENCIA;
            }
            if (v == EstadoAsignacion.FINALIZADA) {
                return Tema.INFO;
            }
            if (v == EstadoSesion.CANCELADA) {
                return Tema.PELIGRO;
            }
            return Tema.NEUTRO;
        }
    }
}
