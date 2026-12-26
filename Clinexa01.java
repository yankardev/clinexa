import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Scanner;

/**
 * Clinexa | Proyecto Integrador | Práctica 01 (JDK 21)
 *
 * java Clinexa01.java reto     Preguntas en consola. Responde S o N.
 * java Clinexa01.java          Seis pruebas con su solución.
 *
 * Ejemplo independiente de la web. Todas las personas son ficticias.
 * Solo resuelve el cruce de dos citas. Asume bloques válidos de 30 minutos.
 * El ejemplo usa nombres cortos únicos. Una API real compararía identificadores.
 */
public class Clinexa01 {
    // Un record agrupa los datos que necesitamos para tomar la decisión.
    record Cita(String paciente, String medico, LocalDate fecha, LocalTime hora, boolean cancelada) {}

    // 1. Lee la regla y predice lo que ocurrirá antes de lanzar las pruebas.
    static boolean hayCruce(Cita existente, Cita solicitud) {
        if (existente.cancelada() || solicitud.cancelada()) {
            return false; // Una cita cancelada ya no bloquea el turno.
        }
        boolean mismoDia = existente.fecha().equals(solicitud.fecha());
        boolean mismaHora = existente.hora().equals(solicitud.hora());
        boolean mismoMedico = existente.medico().equals(solicitud.medico());
        boolean mismoPaciente = existente.paciente().equals(solicitud.paciente());

        // && significa "y". || significa "o" (también admite ambos).
        return mismoDia && mismaHora && (mismoMedico || mismoPaciente);
    }

    // 2. En una agenda basta con encontrar un cruce para rechazar una solicitud.
    static boolean sePuedeReservar(List<Cita> agenda, Cita solicitud) {
        if (solicitud.cancelada()) return false;
        for (Cita existente : agenda) {
            if (hayCruce(existente, solicitud)) return false;
        }
        return true;
    }

    // 3. Cada prueba tiene un resultado esperado que fijamos antes de ejecutar la regla.
    record Caso(Cita existente, Cita solicitud, boolean admite, String motivo) {}

    public static void main(String[] args) {
        boolean reto = args.length > 0 && "reto".equalsIgnoreCase(args[0]);
        Scanner teclado = new Scanner(System.in);
        LocalDate lunes = LocalDate.of(2026, 12, 21); // Fecha fija para repetir el ejemplo.
        LocalTime nueve = LocalTime.of(9, 0);
        Cita ana = new Cita("Ana Torres", "Ríos", lunes, nueve, false);
        Cita anulada = new Cita("Ana Torres", "Ríos", lunes, nueve, true);
        Cita luis = new Cita("Luis Paredes", "Ríos", lunes, nueve, false);

        List<Caso> casos = List.of(
            new Caso(ana, luis, false, "La doctora ya tiene una reserva a las 09:00."),
            new Caso(ana, new Cita("Luis Paredes", "Ríos", lunes, nueve.plusMinutes(30), false),
                    true, "La cita anterior termina a las 09:30. Se puede usar el turno siguiente."),
            new Caso(ana, new Cita("Ana Torres", "Vega", lunes, nueve, false),
                    false, "Ana no puede asistir a dos citas al mismo tiempo."),
            new Caso(ana, new Cita("Luis Paredes", "Vega", lunes, nueve, false),
                    true, "Cambian el médico y el paciente. No hay cruce."),
            new Caso(ana, new Cita("Ana Torres", "Ríos", lunes.plusDays(1), nueve, false),
                    true, "La fecha es diferente."),
            new Caso(anulada, luis, true, "La cancelación dejó el turno libre.")
        );

        int aciertos = 0;
        System.out.println("CLINEXA | Cada caso parte de una sola cita previa e independiente.");
        for (int i = 0; i < casos.size(); i++) {
            Caso caso = casos.get(i);
            System.out.println("\nCASO " + (i + 1));
            System.out.println("En agenda   " + mostrar(caso.existente()));
            System.out.println("Solicitud   " + mostrar(caso.solicitud()));
            if (reto) {
                System.out.print("¿Se puede reservar? [S/N] ");
                String r = "";
                while (!r.equalsIgnoreCase("s") && !r.equalsIgnoreCase("n")) {
                    if (!teclado.hasNextLine()) {
                        System.out.println("Fin del ejercicio. Para ver las soluciones, usa java Clinexa01.java");
                        return;
                    }
                    r = teclado.nextLine().trim();
                    if (!r.equalsIgnoreCase("s") && !r.equalsIgnoreCase("n")) {
                        System.out.print("Escribe S o N y pulsa Enter. ");
                    }
                }
                if (r.equalsIgnoreCase("s") == caso.admite()) {
                    aciertos++;
                    System.out.print("Correcto. ");
                } else {
                    System.out.print("Revisa tu respuesta. ");
                }
            }
            boolean resultado = sePuedeReservar(List.of(caso.existente()), caso.solicitud());
            if (resultado != caso.admite()) {
                throw new AssertionError("Falló el caso " + (i + 1) + ". " + caso.motivo());
            }
            System.out.println((resultado ? "ACEPTAR. " : "RECHAZAR. ") + caso.motivo());
        }
        if (reto) System.out.println("\nAciertos  " + aciertos + " de " + casos.size());
        System.out.println("Pruebas superadas  " + casos.size() + " de " + casos.size());
    }

    private static String mostrar(Cita c) {
        return c.paciente() + " | Dra. " + c.medico() + " | " + c.fecha() + " " + c.hora()
                + (c.cancelada() ? " | CANCELADA" : "");
    }
}
