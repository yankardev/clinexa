package pe.clinexa;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AgendaService {
    // Cada record reúne los datos de un resultado que la API puede devolver.
    public record Especialidad(int id, String nombre) {}
    public record Medico(int id, String nombre, int especialidadId) {}
    public record Horario(String hora, ReglaHorario.Estado estado) {}
    public enum Turno { DIA, TARDE }

    private static final LocalDate FECHA_EJEMPLO = LocalDate.of(2026, 12, 22);
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    // Catálogo ficticio en memoria. Los números son identificadores, no posiciones.
    private final List<Especialidad> especialidades = List.of(
            new Especialidad(1, "Medicina general"), new Especialidad(2, "Pediatría"),
            new Especialidad(3, "Dermatología"), new Especialidad(4, "Cardiología"),
            new Especialidad(5, "Ginecología"), new Especialidad(6, "Oftalmología"));

    private final List<Medico> medicos = List.of(
            new Medico(1, "Valeria Ríos", 1), new Medico(4, "Bruno Cabrera", 1),
            new Medico(2, "Mateo Silva", 2), new Medico(5, "Arturo Medina", 2),
            new Medico(3, "Lucía Vega", 3), new Medico(6, "Fernanda Díaz", 3),
            new Medico(7, "Ana Acosta", 4), new Medico(8, "Pedro Flores", 4),
            new Medico(9, "Diana Peña", 5), new Medico(10, "Martín Vargas", 5),
            new Medico(11, "Isabel Gil", 6), new Medico(12, "César Paredes", 6));

    public List<Especialidad> especialidades() {
        return especialidades;
    }

    public boolean existeEspecialidad(int id) {
        return especialidades.stream().anyMatch(e -> e.id() == id);
    }

    public List<Medico> medicosDe(int especialidadId) {
        return medicos.stream().filter(m -> m.especialidadId() == especialidadId).toList();
    }

    public boolean existeMedico(int id) {
        return medicos.stream().anyMatch(m -> m.id() == id);
    }

    public List<Horario> horarios(int medicoId, LocalDate fecha, Turno turno) {
        // Solo la Dra. Peña tiene citas y pausas en la fecha del ejemplo.
        boolean esEjemplo = medicoId == 9 && fecha.equals(FECHA_EJEMPLO);
        LocalTime inicio = LocalTime.of(turno == Turno.DIA ? 8 : 14, 0);
        List<Horario> bloques = new ArrayList<>();

        // Ocho comienzos de consulta, separados por 30 minutos.
        for (int bloque = 0; bloque < 8; bloque++) {
            String hora = inicio.plusMinutes(bloque * 30L).format(FORMATO_HORA);
            boolean atiende = !(esEjemplo && ("09:30".equals(hora) || "10:00".equals(hora)));
            boolean hayCita = esEjemplo && ("08:00".equals(hora) || "08:30".equals(hora));
            boolean retencion = esEjemplo && "11:00".equals(hora);

            ReglaHorario.Estado estado = ReglaHorario.decidir(atiende, hayCita, retencion);
            bloques.add(new Horario(hora, estado));
        }
        return bloques;
    }

    // HU-02. Seleccionamos el estado que corresponde a una hora libre.
    public int contarDisponibles(int medicoId, LocalDate fecha, Turno turno) {
        List<Horario> bloques = horarios(medicoId, fecha, turno);
        return contarPorEstado(bloques, ReglaHorario.Estado.DISPONIBLE);
    }

    // HU-03. Solo se cuentan las citas confirmadas. Una retención es EN_RESERVA.
    public int contarReservados(int medicoId, LocalDate fecha, Turno turno) {
        List<Horario> bloques = horarios(medicoId, fecha, turno);
        return contarPorEstado(bloques, ReglaHorario.Estado.RESERVADO);
    }

    // Este único recorrido sirve para las dos consultas. La lista queda intacta.
    private int contarPorEstado(List<Horario> bloques, ReglaHorario.Estado buscado) {
        int total = 0;
        for (Horario horario : bloques) {
            if (horario.estado() == buscado) {
                total++;
            }
        }
        return total;
    }
}
