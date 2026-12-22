package cl.ufro.isoft.parking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Pruebas de PenaltyCalculator")
class PenaltyCalculatorTest {

    private PenaltyCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PenaltyCalculator();
    }

    @ParameterizedTest(name = "exceso={0}, reincidente={1}, zonaReservada={2} => {3}")
    @CsvSource({
            "0, false, false, 0",
            "0, true, true, 0",
            "-1, false, false, 0",
            "-60, true, true, 0",
            "1, false, false, 5000",
            "60, false, false, 5000",
            "61, false, false, 8000",
            "120, false, false, 8000",
            "121, false, false, 11000",
            "180, false, false, 11000",
            "181, false, false, 14000",
            "240, false, false, 14000",
            "241, false, false, 17000",
            "300, false, false, 17000",
            "301, false, false, 20000",
            "600, false, false, 20000",
            "1440, false, false, 20000"
    })
    void penalidadBasePorTramosDeExceso(int excessMinutes, boolean repeatOffender,
                                        boolean reservedZone, int expected) {
        assertEquals(expected, calculator.calculate(excessMinutes, repeatOffender, reservedZone));
    }

    @ParameterizedTest(name = "exceso={0}, reincidente={1}, zonaReservada={2} => {3}")
    @CsvSource({
            "1, true, false, 9000",
            "60, true, false, 9000",
            "61, true, false, 12000",
            "301, true, false, 24000",
            "1, false, true, 15000",
            "60, false, true, 15000",
            "61, false, true, 18000",
            "301, false, true, 30000"
    })
    void recargosPorReincidenciaYZonaReservada(int excessMinutes, boolean repeatOffender,
                                               boolean reservedZone, int expected) {
        assertEquals(expected, calculator.calculate(excessMinutes, repeatOffender, reservedZone));
    }

    @Test
    @DisplayName("Zona reservada tiene prioridad sobre reincidente cuando ambos son true")
    void zonaReservadaTienePrioridadSobreReincidente() {
        assertEquals(15000, calculator.calculate(30, true, true));
    }
}
