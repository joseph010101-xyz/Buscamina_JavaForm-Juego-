import java.util.Random;
import java.awt.Color;

public class BuscaMina {
    
    // Constantes del juego
    private final int FILAS;
    private final int COLUMNAS;  
    private final int TOTAL_MINAS;
    
    // Variables del estado del juego
    private boolean[][] minas;
    private boolean[][] revelado;
    private boolean[][] marcado;
    private int[][] numeros;
    private boolean juegoTerminado;
    private boolean juegoGanado;
    private int celdasReveladas;
    private int minasRestantes;
    private boolean primerClick; // Nuevo: para evitar mina en primer click
    private long tiempoInicio;   // Nuevo: para cronómetro
    private long tiempoFin;      // Nuevo: para cronómetro
    
    // Constructor
    public BuscaMina(int filas, int columnas, int totalMinas) {
        this.FILAS = filas;
        this.COLUMNAS = columnas;
        this.TOTAL_MINAS = totalMinas;
        
        // Validación de parámetros
        if (totalMinas >= filas * columnas) {
            throw new IllegalArgumentException("Demasiadas minas para el tamaño del tablero");
        }
        
        // Inicializar arrays
        this.minas = new boolean[FILAS][COLUMNAS];
        this.revelado = new boolean[FILAS][COLUMNAS];
        this.marcado = new boolean[FILAS][COLUMNAS];
        this.numeros = new int[FILAS][COLUMNAS];
        
        inicializarJuego();
    }
    
    // Constructor por defecto (10x10 con 15 minas)
    public BuscaMina() {
        this(10, 10, 15);
    }
    
    // Constructores para dificultades predefinidas
    public static BuscaMina crearFacil() {
        return new BuscaMina(9, 9, 10);
    }
    
    public static BuscaMina crearMedio() {
        return new BuscaMina(16, 16, 40);
    }
    
    public static BuscaMina crearDificil() {
        return new BuscaMina(16, 30, 99);
    }
    
    /**
     * Inicializa un nuevo juego
     */
    public void inicializarJuego() {
        juegoTerminado = false;
        juegoGanado = false;
        celdasReveladas = 0;
        minasRestantes = TOTAL_MINAS;
        primerClick = true;
        tiempoInicio = 0;
        tiempoFin = 0;
        
        // Limpiar arrays
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                minas[i][j] = false;
                revelado[i][j] = false;
                marcado[i][j] = false;
                numeros[i][j] = 0;
            }
        }
    }
    
    /**
     * Coloca las minas aleatoriamente en el tablero, evitando la primera posición clickeada
     */
    private void colocarMinas(int filaEvitar, int columnaEvitar) {
        Random random = new Random();
        int minasColocadas = 0;
        
        while (minasColocadas < TOTAL_MINAS) {
            int fila = random.nextInt(FILAS);
            int columna = random.nextInt(COLUMNAS);
            
            // Evitar colocar mina en la primera posición clickeada y sus adyacentes
            if (!minas[fila][columna] && !esPosicionProhibida(fila, columna, filaEvitar, columnaEvitar)) {
                minas[fila][columna] = true;
                minasColocadas++;
            }
        }
        
        calcularNumeros();
    }
    
    /**
     * Verifica si una posición está prohibida para colocar mina (primera jugada)
     */
    private boolean esPosicionProhibida(int fila, int columna, int filaEvitar, int columnaEvitar) {
        return Math.abs(fila - filaEvitar) <= 1 && Math.abs(columna - columnaEvitar) <= 1;
    }
    
    /**
     * Coloca las minas aleatoriamente en el tablero (versión original)
     */
    private void colocarMinas() {
        Random random = new Random();
        int minasColocadas = 0;
        
        while (minasColocadas < TOTAL_MINAS) {
            int fila = random.nextInt(FILAS);
            int columna = random.nextInt(COLUMNAS);
            
            if (!minas[fila][columna]) {
                minas[fila][columna] = true;
                minasColocadas++;
            }
        }
    }
    
    /**
     * Calcula los números para cada celda (cantidad de minas adyacentes)
     */
    private void calcularNumeros() {
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                if (!minas[i][j]) {
                    numeros[i][j] = contarMinasAdyacentes(i, j);
                }
            }
        }
    }
    
    /**
     * Cuenta las minas adyacentes a una celda específica
     */
    private int contarMinasAdyacentes(int fila, int columna) {
        int contador = 0;
        
        for (int i = fila - 1; i <= fila + 1; i++) {
            for (int j = columna - 1; j <= columna + 1; j++) {
                if (esPosicionValida(i, j) && minas[i][j]) {
                    contador++;
                }
            }
        }
        
        return contador;
    }
    
    /**
     * Verifica si una posición está dentro del tablero
     */
    private boolean esPosicionValida(int fila, int columna) {
        return fila >= 0 && fila < FILAS && columna >= 0 && columna < COLUMNAS;
    }
    
    /**
     * Revela una celda y sus adyacentes si es necesario
     * @param fila Fila de la celda
     * @param columna Columna de la celda
     * @return true si se reveló exitosamente, false si era una mina
     */
    public boolean revelarCelda(int fila, int columna) {
        // Verificar si la posición es válida
        if (!esPosicionValida(fila, columna)) {
            return false;
        }
        
        // No hacer nada si ya está revelada, marcada o el juego terminó
        if (revelado[fila][columna] || marcado[fila][columna] || juegoTerminado) {
            return false;
        }
        
        // Primer click: colocar minas evitando esta posición
        if (primerClick) {
            primerClick = false;
            tiempoInicio = System.currentTimeMillis();
            colocarMinas(fila, columna);
        }
        
        revelado[fila][columna] = true;
        celdasReveladas++;
        
        // Si es una mina, terminar el juego
        if (minas[fila][columna]) {
            juegoTerminado = true;
            juegoGanado = false;
            tiempoFin = System.currentTimeMillis();
            return false;
        }
        
        // Si es una celda vacía (sin minas adyacentes), revelar celdas adyacentes
        if (numeros[fila][columna] == 0) {
            for (int i = fila - 1; i <= fila + 1; i++) {
                for (int j = columna - 1; j <= columna + 1; j++) {
                    if (esPosicionValida(i, j)) {
                        revelarCelda(i, j);
                    }
                }
            }
        }
        
        // Verificar si se ganó el juego
        verificarVictoria();
        
        return true;
    }
    
    /**
     * NUEVO: Revela automáticamente celdas adyacentes cuando se hace click en número
     * y hay suficientes banderas marcadas
     */
    public boolean revelarAdyacentes(int fila, int columna) {
        if (!esPosicionValida(fila, columna) || !revelado[fila][columna] || 
            minas[fila][columna] || juegoTerminado) {
            return false;
        }
        
        int banderasAdyacentes = contarBanderasAdyacentes(fila, columna);
        
        if (banderasAdyacentes == numeros[fila][columna]) {
            boolean exito = true;
            for (int i = fila - 1; i <= fila + 1; i++) {
                for (int j = columna - 1; j <= columna + 1; j++) {
                    if (esPosicionValida(i, j) && !revelado[i][j] && !marcado[i][j]) {
                        if (!revelarCelda(i, j)) {
                            exito = false;
                        }
                    }
                }
            }
            return exito;
        }
        
        return false;
    }
    
    /**
     * NUEVO: Cuenta las banderas adyacentes a una celda
     */
    private int contarBanderasAdyacentes(int fila, int columna) {
        int contador = 0;
        
        for (int i = fila - 1; i <= fila + 1; i++) {
            for (int j = columna - 1; j <= columna + 1; j++) {
                if (esPosicionValida(i, j) && marcado[i][j]) {
                    contador++;
                }
            }
        }
        
        return contador;
    }
    
    /**
     * Marca o desmarca una celda con bandera
     */
    public boolean marcarCelda(int fila, int columna) {
        // Verificar si la posición es válida
        if (!esPosicionValida(fila, columna)) {
            return false;
        }
        
        // No hacer nada si ya está revelada o el juego terminó
        if (revelado[fila][columna] || juegoTerminado) {
            return false;
        }
        
        marcado[fila][columna] = !marcado[fila][columna];
        
        // Actualizar contador de minas restantes
        if (marcado[fila][columna]) {
            minasRestantes--;
        } else {
            minasRestantes++;
        }
        
        return true;
    }
    
    /**
     * Verifica si el jugador ha ganado
     */
    private void verificarVictoria() {
        if (celdasReveladas == (FILAS * COLUMNAS - TOTAL_MINAS)) {
            juegoTerminado = true;
            juegoGanado = true;
            tiempoFin = System.currentTimeMillis();
            minasRestantes = 0;
            
            // Marcar automáticamente todas las minas restantes
            marcarMinasRestantes();
        }
    }
    
    /**
     * NUEVO: Marca automáticamente todas las minas cuando se gana
     */
    private void marcarMinasRestantes() {
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                if (minas[i][j] && !marcado[i][j]) {
                    marcado[i][j] = true;
                }
            }
        }
    }
    
    /**
     * Revela todas las minas (para cuando se pierde el juego)
     */
    public void revelarTodasLasMinas() {
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                if (minas[i][j]) {
                    revelado[i][j] = true;
                }
            }
        }
    }
    
    /**
     * NUEVO: Obtiene el color apropiado para el número
     */
    public Color getColorNumero(int numero) {
        switch (numero) {
            case 1: return Color.BLUE;
            case 2: return Color.GREEN;
            case 3: return Color.RED;
            case 4: return Color.MAGENTA;
            case 5: return Color.ORANGE;
            case 6: return Color.CYAN;
            case 7: return Color.BLACK;
            case 8: return Color.GRAY;
            default: return Color.BLACK;
        }
    }
    
    /**
     * NUEVO: Obtiene el tiempo transcurrido en segundos
     */
    public long getTiempoTranscurrido() {
        if (tiempoInicio == 0) return 0;
        if (tiempoFin > 0) return (tiempoFin - tiempoInicio) / 1000;
        return (System.currentTimeMillis() - tiempoInicio) / 1000;
    }
    
    /**
     * NUEVO: Calcula el porcentaje de progreso
     */
    public double getPorcentajeProgreso() {
        int totalCeldas = FILAS * COLUMNAS - TOTAL_MINAS;
        return totalCeldas > 0 ? (double) celdasReveladas / totalCeldas * 100 : 0;
    }
    
    /**
     * NUEVO: Verifica si una mina está marcada incorrectamente
     */
    public boolean esMinaMarcadaIncorrecta(int fila, int columna) {
        return esPosicionValida(fila, columna) && marcado[fila][columna] && !minas[fila][columna];
    }
    
    /**
     * NUEVO: Obtiene estadísticas del juego
     */
    public String getEstadisticas() {
        return String.format("Celdas reveladas: %d/%d | Minas restantes: %d | Tiempo: %d segundos | Progreso: %.1f%%",
                celdasReveladas, FILAS * COLUMNAS - TOTAL_MINAS, minasRestantes, 
                getTiempoTranscurrido(), getPorcentajeProgreso());
    }
    
    // Métodos getter existentes...
    
    public boolean esMina(int fila, int columna) {
        return esPosicionValida(fila, columna) && minas[fila][columna];
    }
    
    public boolean estaRevelado(int fila, int columna) {
        return esPosicionValida(fila, columna) && revelado[fila][columna];
    }
    
    public boolean estaMarcado(int fila, int columna) {
        return esPosicionValida(fila, columna) && marcado[fila][columna];
    }
    
    public int getNumero(int fila, int columna) {
        return esPosicionValida(fila, columna) ? numeros[fila][columna] : 0;
    }
    
    public boolean isJuegoTerminado() {
        return juegoTerminado;
    }
    
    public boolean isJuegoGanado() {
        return juegoGanado;
    }
    
    public int getFilas() {
        return FILAS;
    }
    
    public int getColumnas() {
        return COLUMNAS;
    }
    
    public int getTotalMinas() {
        return TOTAL_MINAS;
    }
    
    public int getMinasRestantes() {
        return minasRestantes;
    }
    
    public int getCeldasReveladas() {
        return celdasReveladas;
    }
    
    /**
     * Obtiene el estado de una celda como string para mostrar en la interfaz
     */
    public String getEstadoCelda(int fila, int columna) {
        if (!esPosicionValida(fila, columna)) {
            return "";
        }
        
        if (marcado[fila][columna]) {
            return "🚩";
        }
        
        if (!revelado[fila][columna]) {
            return "";
        }
        
        if (minas[fila][columna]) {
            return "💣";
        }
        
        if (numeros[fila][columna] > 0) {
            return String.valueOf(numeros[fila][columna]);
        }
        
        return "";
    }
    
    /**
     * Reinicia el juego
     */
    public void nuevoJuego() {
        inicializarJuego();
    }
}