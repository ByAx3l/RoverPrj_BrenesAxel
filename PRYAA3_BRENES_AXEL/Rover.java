import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

public class Rover {
    // === Atributos ===
    private static int cantidadRovers = 0;

    private String codigo;
    private String nombre;

    private double potenciaInicial;
    private double potenciaDisponible;

    private int recargasMaximas;
    private int recargasDisponibles;

    private int posicionInicialX;
    private int posicionInicialY;
    private int posicionActualX;
    private int posicionActualY;

    private double umbralDeteccion;
    private double consumoMovimiento;
    private double consumoDeteccion;

    private int cantidadDetecciones;

    private ArrayList<ArrayList<String>> mandatosExitosos;
    private ArrayList<ArrayList<String>> mandatosFallidos;

    // === Constructores ===
    public Rover(String nombre) {
        this(nombre, 100.0);
    }

    public Rover(String nombre, double potenciaInicial) {
        cantidadRovers++;
        this.codigo = "RVR-" + cantidadRovers;

        this.nombre = nombre;

        this.potenciaInicial = potenciaInicial;
        this.potenciaDisponible = potenciaInicial;

        this.recargasMaximas = 5;
        this.recargasDisponibles = 5;

        this.posicionInicialX = 0;
        this.posicionInicialY = 0;
        this.posicionActualX = posicionInicialX;
        this.posicionActualY = posicionInicialY;

        this.umbralDeteccion = 0.5;
        this.consumoMovimiento = 0.5;
        this.consumoDeteccion = 0.25;

        this.cantidadDetecciones = 0;

        this.mandatosExitosos = new ArrayList<>();
        this.mandatosFallidos = new ArrayList<>();
    }

    // === Métodos de movimiento ===
    public void moverAdelante() {
        ejecutarMovimiento("Mover adelante", 0, 1);
    }

    public void moverAtras() {
        ejecutarMovimiento("Mover atrás", 0, -1);
    }

    public void moverDerecha() {
        ejecutarMovimiento("Mover derecha", 1, 0);
    }

    public void moverIzquierda() {
        ejecutarMovimiento("Mover izquierda", -1, 0);
    }

    private void ejecutarMovimiento(String tipo, int dx, int dy) {
        double costoTotal = consumoMovimiento + consumoDeteccion;

        if (!verificarPotenciaActual(costoTotal)) {
            registrarMandato(tipo, false);
            return;
        }

        if (detectarFuga()) {
            registrarMandato(tipo, false);
            return;
        }

        posicionActualX += dx;
        posicionActualY += dy;
        potenciaDisponible -= costoTotal;

        registrarMandato(tipo, true);
    }

    // === Recarga ===
    public void recargar(double unidades) {
        if (validarRecarga() && unidades > 0) {
            potenciaDisponible += unidades;
            recargasDisponibles--;
            registrarMandato("Recarga (" + unidades + ")", true);
        } else {
            registrarMandato("Recarga (" + unidades + ")", false);
        }
    }

    // === Getters ===
    public String getPosicionInicial() {
        return "(" + posicionInicialX + ", " + posicionInicialY + ")";
    }

    public String getPosicionActual() {
        return "(" + posicionActualX + ", " + posicionActualY + ")";
    }

    public double getPotenciaInicial() {
        return potenciaInicial;
    }

    public double getPotenciaActual() {
        return potenciaDisponible;
    }

    public int getCantidadDetecciones() {
        return cantidadDetecciones;
    }

    public static int getCantidadRovers() {
        return cantidadRovers;
    }

    public ArrayList<ArrayList<String>> getMandatosExitosos() {
        return mandatosExitosos;
    }

    public ArrayList<ArrayList<String>> getMandatosFallidos() {
        return mandatosFallidos;
    }

    public ArrayList<ArrayList<String>> getMandatosRecibidos() {
        ArrayList<ArrayList<String>> todos = new ArrayList<>();
        todos.addAll(mandatosExitosos);
        todos.addAll(mandatosFallidos);
        return todos;
    }

    // === Métodos privados ===
    private boolean verificarPotenciaActual(double costo) {
        return potenciaDisponible >= costo;
    }

    private boolean validarRecarga() {
        return recargasDisponibles > 0;
    }

    private boolean detectarFuga() {
        cantidadDetecciones++;
        potenciaDisponible -= consumoDeteccion;
        Random rand = new Random();
        return rand.nextDouble() >= umbralDeteccion;
    }

    private String determinarTimeStamp() {
        Date fecha = new Date(System.currentTimeMillis());
        DateFormat formatoFecha = new SimpleDateFormat("dd/MM/yy HH:mm:ss");
        return formatoFecha.format(fecha);
    }

    private void registrarMandato(String tipo, boolean exito) {
        ArrayList<String> mandato = new ArrayList<>();
        mandato.add(tipo);
        mandato.add(exito ? "Exitoso" : "No posible");
        mandato.add(determinarTimeStamp());
        if (exito) {
            mandatosExitosos.add(mandato);
        } else {
            mandatosFallidos.add(mandato);
        }
    }

    // === toString ===
    @Override
    public String toString() {
        String msg = "";
    
        msg += "========== Ficha del Rover ==========\n";
        msg += "Código: " + codigo + "\n";
        msg += "Nombre: " + nombre + "\n";
        msg += "Potencia (inicial/disponible): " + String.format("%.2f / %.2f", potenciaInicial, potenciaDisponible) + "\n";
        msg += "Posición (inicial → actual): (" + posicionInicialX + "," + posicionInicialY + ") → (" + posicionActualX + "," + posicionActualY + ")\n";
        msg += "Costos (mov/detección): " + String.format("%.2f / %.2f", consumoMovimiento, consumoDeteccion) + "\n";
        msg += "Recargas (disponibles/máximas): " + recargasDisponibles + "/" + recargasMaximas + "\n";
        msg += "Detecciones realizadas: " + cantidadDetecciones + "\n";
        msg += "=====================================\n\n";
    
        msg += "---- Registro de Mandatos EXITOSOS ----\n";
        msg += String.format(" %-4s %-17s %-30s %-20s%n", "N°", "Fecha", "Mandato", "Estado");
    
        for (int i = 0; i < mandatosExitosos.size(); i++) {
            ArrayList<String> m = mandatosExitosos.get(i);
            String tipo = (m.size() > 0) ? m.get(0) : "";
            String estado = (m.size() > 1) ? m.get(1) : "";
            String fecha = (m.size() > 2) ? m.get(2) : "";
            msg += String.format(" %-4d %-17s %-30s %-20s%n", (i + 1), fecha, tipo, estado);
        }
    
        if (mandatosExitosos.isEmpty()) {
            msg += " (sin registros)\n";
        }
    
        msg += "\n";
    
        msg += "---- Registro de Mandatos FALLIDOS ----\n";
        msg += String.format(" %-4s %-17s %-30s %-20s%n", "N°", "Fecha", "Mandato", "Estado");
    
        for (int i = 0; i < mandatosFallidos.size(); i++) {
            ArrayList<String> m = mandatosFallidos.get(i);
            String tipo = (m.size() > 0) ? m.get(0) : "";
            String estado = (m.size() > 1) ? m.get(1) : "";
            String fecha = (m.size() > 2) ? m.get(2) : "";
            msg += String.format(" %-4d %-17s %-30s %-20s%n", (i + 1), fecha, tipo, estado);
        }
    
        if (mandatosFallidos.isEmpty()) {
            msg += " (sin registros)\n";
        }
    
        return msg;
    }
}