import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class BuscaMinasCellRenderer extends DefaultTableCellRenderer {
    
    private BuscaMina juego;
    
    public BuscaMinasCellRenderer(BuscaMina juego) {
        this.juego = juego;
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(new Font("Arial", Font.BOLD, 16));
    }
    
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, 
            boolean isSelected, boolean hasFocus, int row, int column) {
        
        Component component = super.getTableCellRendererComponent(table, value, 
                isSelected, hasFocus, row, column);
        
        // Configurar colores y apariencia según el estado de la celda
        if (juego.estaMarcado(row, column)) {
            // Celda marcada con bandera
            setBackground(Color.YELLOW);
            setForeground(Color.RED);
            
        } else if (juego.estaRevelado(row, column)) {
            if (juego.esMina(row, column)) {
                // Mina revelada (juego perdido)
                setBackground(Color.RED);
                setForeground(Color.BLACK);
            } else {
                // Celda revelada normal
                setBackground(Color.LIGHT_GRAY);
                
                // Color del número según la cantidad
                int numero = juego.getNumero(row, column);
                if (numero > 0) {
                    setForeground(juego.getColorNumero(numero));
                } else {
                    setForeground(Color.BLACK);
                }
            }
        } else {
            // Celda no revelada
            setBackground(Color.GRAY);
            setForeground(Color.BLACK);
        }
        
        // Destacar si la celda está seleccionada
        if (isSelected) {
            setBackground(getBackground().darker());
        }
        
        // Borde para mejor visualización
        setBorder(BorderFactory.createRaisedBevelBorder());
        
        return component;
    }
    
    // Método para actualizar la referencia del juego
    public void setJuego(BuscaMina nuevoJuego) {
        this.juego = nuevoJuego;
    }
}