import javax.swing.table.AbstractTableModel;
import java.awt.Color;

public class BuscaMinasTableModel extends AbstractTableModel {
    
    private BuscaMina juego;
    
    public BuscaMinasTableModel(BuscaMina juego) {
        this.juego = juego;
    }
    
    @Override
    public int getRowCount() {
        return juego.getFilas();
    }
    
    @Override
    public int getColumnCount() {
        return juego.getColumnas();
    }
    
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return juego.getEstadoCelda(rowIndex, columnIndex);
    }
    
    @Override
    public String getColumnName(int column) {
        return ""; // Sin nombres de columna
    }
    
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false; // Las celdas no son editables directamente
    }
    
    // Método para actualizar la tabla después de cada jugada
    public void actualizarTabla() {
        fireTableDataChanged();
    }
    
    // Método para actualizar una celda específica
    public void actualizarCelda(int fila, int columna) {
        fireTableCellUpdated(fila, columna);
    }
    
    // Método para cambiar el juego (nuevo juego)
    public void setJuego(BuscaMina nuevoJuego) {
        this.juego = nuevoJuego;
        fireTableStructureChanged();
    }
    
    // Método para obtener referencia al juego
    public BuscaMina getJuego() {
        return juego;
    }
}