package pe.clinexa;

// Recibe tres hechos del mismo bloque y decide un solo estado.
public class ReglaHorario {
    public enum Estado { SIN_ATENCION, RESERVADO, EN_RESERVA, DISPONIBLE }

    public static Estado decidir(boolean atiende, boolean hayCita, boolean retencionVigente) {
        // El primer return que se ejecuta termina la decisión para esta hora.
        if (!atiende) {
            return Estado.SIN_ATENCION;
        }
        if (hayCita) {
            return Estado.RESERVADO;
        }
        if (retencionVigente) {
            return Estado.EN_RESERVA;
        }
        return Estado.DISPONIBLE;
    }

    // Demostración opcional de la primera sesión. Se puede ejecutar sin Spring.
    public static void main(String[] args) {
        record Caso(String ejemplo, boolean atiende, boolean cita, boolean retencion, Estado esperado) {}
        Caso[] casos = {
            new Caso("08:00", true, true, false, Estado.RESERVADO),
            new Caso("11:00", true, false, true, Estado.EN_RESERVA),
            new Caso("09:00", true, false, false, Estado.DISPONIBLE),
            new Caso("09:30", false, false, false, Estado.SIN_ATENCION),
            new Caso("Cita y retención", true, true, true, Estado.RESERVADO)
        };
        int aciertos = 0;
        for (Caso caso : casos) {
            Estado obtenido = decidir(caso.atiende(), caso.cita(), caso.retencion());
            if (obtenido == caso.esperado()) {
                aciertos++;
            }
            System.out.printf("%s | esperado %s | obtenido %s%n", caso.ejemplo(), caso.esperado(), obtenido);
        }
        System.out.printf("Reglas correctas %d de %d%n", aciertos, casos.length);
    }
}
