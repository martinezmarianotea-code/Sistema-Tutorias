package mx.edu.tutorias.vista.componentes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.table.AbstractTableModel;

/**
 * Modelo de tabla genérico: cada columna se define con un título,
 * su tipo y una función que extrae el valor del objeto del renglón.
 *
 * @param <T> tipo de objeto mostrado en cada renglón
 */
public class ModeloTabla<T> extends AbstractTableModel {

    /** Definición de una columna. */
    public record Columna<T>(String titulo, Class<?> tipo, int ancho, Function<T, Object> valor) {
    }

    private final List<Columna<T>> columnas = new ArrayList<>();
    private List<T> datos = new ArrayList<>();

    public ModeloTabla<T> columna(String titulo, int ancho, Function<T, Object> valor) {
        return columna(titulo, Object.class, ancho, valor);
    }

    public ModeloTabla<T> columna(String titulo, Class<?> tipo, int ancho, Function<T, Object> valor) {
        columnas.add(new Columna<>(titulo, tipo, ancho, valor));
        return this;
    }

    public void setDatos(List<T> nuevos) {
        datos = new ArrayList<>(nuevos);
        fireTableDataChanged();
    }

    public T get(int fila) {
        return datos.get(fila);
    }

    public List<Columna<T>> getColumnas() {
        return columnas;
    }

    @Override
    public int getRowCount() {
        return datos.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.size();
    }

    @Override
    public String getColumnName(int columna) {
        return columnas.get(columna).titulo();
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        return columnas.get(columna).tipo();
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        return columnas.get(columna).valor().apply(datos.get(fila));
    }
}
