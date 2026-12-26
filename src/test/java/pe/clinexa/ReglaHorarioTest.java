package pe.clinexa;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static pe.clinexa.ReglaHorario.Estado.*;
import static pe.clinexa.ReglaHorario.decidir;

class ReglaHorarioTest {
    @Test void unaCitaActivaOcupaLaHora() {
        assertEquals(RESERVADO, decidir(true, true, false));
    }
    @Test void mientrasPagaSeRetieneElCupo() {
        assertEquals(EN_RESERVA, decidir(true, false, true));
    }
    @Test void sinCitaNiRetencionSePuedeReservar() {
        assertEquals(DISPONIBLE, decidir(true, false, false));
    }
    @Test void unaPausaNoCuentaComoReserva() {
        assertEquals(SIN_ATENCION, decidir(false, false, false));
    }
    @Test void laCitaPrevaleceSobreLaRetencion() {
        assertEquals(RESERVADO, decidir(true, true, true));
    }
}
