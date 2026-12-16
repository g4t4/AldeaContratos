package cl.duoc.aldea.model;

// Recolección: el jugador reúne recursos.
// ✔ ENTREGADO: constructor completo y getTipo().
public class ContratoRecoleccion extends Contrato {

    public static final String TIPO = "RECOLECCION";
    public static final int TAMANO_STACK = 64;

    // Contrato leído desde MySQL (lo usará el DAO en la MISIÓN 3).
    public ContratoRecoleccion(int id, String codigo, String descripcion, int unidades,
                               int recompensaBase, boolean completado) {
        super(id, codigo, descripcion, unidades, recompensaBase, completado);
    }

    // Constructor sobrecargado: contrato nuevo (sin id y pendiente).
    public ContratoRecoleccion(String codigo, String descripcion, int unidades, int recompensaBase) {
        super(codigo, descripcion, unidades, recompensaBase);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularRecompensa() {
        // Solo cuentan los stacks completos (división entera).
        return getRecompensaBase() + getUnidades() / TAMANO_STACK;
    }
}
