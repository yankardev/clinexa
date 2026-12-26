package pe.clinexa;

import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

// Spring convierte los valores que devuelven estos métodos en respuestas HTTP.
@RestController
@RequestMapping("/api")
public class AgendaController {
    private final AgendaService agenda;

    // Spring entrega aquí el servicio que usaremos en las cinco consultas.
    public AgendaController(AgendaService agenda) {
        this.agenda = agenda;
    }

    @GetMapping("/especialidades")
    public List<AgendaService.Especialidad> especialidades() {
        return agenda.especialidades();
    }

    @GetMapping("/especialidades/{id}/medicos")
    public List<AgendaService.Medico> medicos(@PathVariable int id) {
        if (!agenda.existeEspecialidad(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Especialidad inexistente");
        }
        return agenda.medicosDe(id);
    }

    // Devuelve todos los bloques. La interfaz puede tachar las horas ya reservadas.
    @GetMapping("/medicos/{id}/horarios")
    public List<AgendaService.Horario> horarios(
            @PathVariable int id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(defaultValue = "DIA") AgendaService.Turno turno) {
        validarMedico(id);
        return agenda.horarios(id, fecha, turno);
    }

    @GetMapping("/medicos/{id}/horarios/total-disponibles")
    public int totalDisponibles(
            @PathVariable int id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(defaultValue = "DIA") AgendaService.Turno turno) {
        validarMedico(id);
        return agenda.contarDisponibles(id, fecha, turno);
    }

    // HU-03. Spring lee el ID de la ruta, y la fecha y el turno de la consulta.
    @GetMapping("/medicos/{id}/horarios/total-reservados")
    public int totalReservados(
            @PathVariable int id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(defaultValue = "DIA") AgendaService.Turno turno) {
        validarMedico(id);
        return agenda.contarReservados(id, fecha, turno);
    }

    // Las tres consultas de agenda devuelven 404 si el ID no está en el catálogo.
    private void validarMedico(int id) {
        if (!agenda.existeMedico(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Médico inexistente");
        }
    }
}
