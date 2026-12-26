package pe.clinexa;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static pe.clinexa.AgendaService.Turno.DIA;
import static pe.clinexa.AgendaService.Turno.TARDE;
import static pe.clinexa.ReglaHorario.Estado.EN_RESERVA;

class ConteoAgendaTest {
    private final AgendaService agenda = new AgendaService();
    private final LocalDate fecha = LocalDate.of(2026, 12, 22);

    @Test void cuentaDosCitasConfirmadasAunqueHayUnaRetencion() {
        // Las 11:00 siguen en espera. Solo se suman las 08:00 y las 08:30.
        assertEquals(EN_RESERVA, agenda.horarios(9, fecha, DIA).get(6).estado());
        assertEquals(2, agenda.contarReservados(9, fecha, DIA));
    }

    @Test void quedanTresCuposLibresDeDia() {
        assertEquals(3, agenda.contarDisponibles(9, fecha, DIA));
    }

    @Test void porLaTardeEstanLibresLosOchoBloques() {
        assertEquals(0, agenda.contarReservados(9, fecha, TARDE));
        assertEquals(8, agenda.contarDisponibles(9, fecha, TARDE));
    }

    @Test void lasCitasDeLaDoctoraNoAfectanAOtroMedico() {
        assertEquals(0, agenda.contarReservados(10, fecha, DIA));
        assertEquals(8, agenda.contarDisponibles(10, fecha, DIA));
    }

    @Test void lasCitasDelEjemploNoPasanAlDiaSiguiente() {
        assertEquals(0, agenda.contarReservados(9, fecha.plusDays(1), DIA));
        assertEquals(8, agenda.contarDisponibles(9, fecha.plusDays(1), DIA));
    }

    @Test void dosConsultasSeguidasDevuelvenElMismoTotal() {
        assertEquals(2, agenda.contarReservados(9, fecha, DIA));
        assertEquals(2, agenda.contarReservados(9, fecha, DIA));
    }
}
