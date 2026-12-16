package cl.duoc.aldea.model;

// Construcción: el jugador coloca bloques.
// ✔ ENTREGADO: constructor completo, constantes y getTipo().
public class ContratoConstruccion extends Contrato {

    public static final String TIPO = "CONSTRUCCION";
    public static final int BLOQUES_POR_TRAMO = 100;
    public static final int ESMERALDAS_POR_TRAMO = 3;
    public static final int UMBRAL_GRAN_OBRA = 1000;
    public static final int BONO_GRAN_OBRA = 10;

    // Contrato leído desde MySQL (lo usará el DAO en la MISIÓN 3).
    public ContratoConstruccion(int id, String codigo, String descripcion, int unidades,
                                int recompensaBase, boolean completado) {
        super(id, codigo, descripcion, unidades, recompensaBase, completado);
    }

    // Constructor sobrecargado: contrato nuevo (sin id y pendiente).
    public ContratoConstruccion(String codigo, String descripcion, int unidades, int recompensaBase) {
        super(codigo, descripcion, unidades, recompensaBase);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularRecompensa() {
        int recompensa = getRecompensaBase() + (getUnidades() / BLOQUES_POR_TRAMO) * ESMERALDAS_POR_TRAMO;
        if (getUnidades() >= UMBRAL_GRAN_OBRA) {
            recompensa += BONO_GRAN_OBRA;
        }
        return recompensa;
    }
}
