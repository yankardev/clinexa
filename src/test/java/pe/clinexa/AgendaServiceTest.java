package pe.clinexa;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static pe.clinexa.AgendaService.Turno.*;

class AgendaServiceTest {
    private final AgendaService agenda = new AgendaService();
    private final LocalDate fecha = LocalDate.of(2026, 12, 22);

    @Test void haySeisEspecialidadesConDosMedicosCadaUna() {
        assertEquals(6, agenda.especialidades().size());
        for (var e : agenda.especialidades()) assertEquals(2, agenda.medicosDe(e.id()).size());
        assertTrue(agenda.existeMedico(9));
        assertFalse(agenda.existeMedico(99));
    }

    @Test void siempreSeVenLasOchoHorasDeCadaTurno() {
        var dia = agenda.horarios(9, fecha, DIA);
        var tarde = agenda.horarios(9, fecha, TARDE);
        assertEquals(8, dia.size());
        assertEquals("08:00", dia.getFirst().hora());
        assertEquals("11:30", dia.getLast().hora());
        assertEquals(8, tarde.size());
        assertEquals("14:00", tarde.getFirst().hora());
        assertEquals("17:30", tarde.getLast().hora());
    }

    @Test
    void unaHoraReservadaSigueVisible() {
        var horarios = agenda.horarios(9, fecha, DIA);
        assertEquals(8,horarios.size());
        assertEquals("08:00", horarios.getFirst().hora());
        assertEquals(ReglaHorario.Estado.RESERVADO, horarios.getFirst().estado());
    }
}
