package pe.clinexa;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static pe.clinexa.AgendaService.Turno.DIA;

// Se llama directamente al controlador. Postman prueba las rutas HTTP del servidor.
class AgendaControllerTest {
    private final AgendaController controller = new AgendaController(new AgendaService());
    private final LocalDate fecha = LocalDate.of(2026, 12, 22);

    @Test void elControladorConservaLosDosTotales() {
        assertEquals(2, controller.totalReservados(9, fecha, DIA));
        assertEquals(3, controller.totalDisponibles(9, fecha, DIA));
    }

    @Test void elMedicoInexistenteProduce404() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.totalReservados(99, fecha, DIA));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }
}
