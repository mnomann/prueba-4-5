package cl.ufro.isoft.parking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Pruebas de ParkingFeeCalculator")
class ParkingFeeCalculatorTest {

    private ParkingFeeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ParkingFeeCalculator();
    }

    @Nested
    @DisplayName("Validacion de minutos")
    class MinutosInvalidos {

        @ParameterizedTest(name = "minutes={0} debe lanzar IllegalArgumentException")
        @ValueSource(ints = {-1, -60, 1441, 2000})
        void minutosFueraDeRangoLanzanExcepcion(int minutes) {
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.calculate(minutes, "CAR", false));
        }

        @Test
        @DisplayName("1440 minutos es el maximo permitido")
        void minutosMaximoPermitido() {
            assertEquals(9600, calculator.calculate(1440, "CAR", false));
        }
    }

    @Nested
    @DisplayName("Validacion de tipo de vehiculo")
    class TiposInvalidos {

        @Test
        @DisplayName("vehicleType null lanza IllegalArgumentException")
        void tipoNuloLanzaExcepcion() {
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.calculate(60, null, false));
        }

        @ParameterizedTest(name = "vehicleType={0} lanza IllegalArgumentException")
        @ValueSource(strings = {"", "car", "TRUCK", "BUS", " car"})
        void tipoDesconocidoLanzaExcepcion(String vehicleType) {
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.calculate(60, vehicleType, false));
        }
    }

    @Nested
    @DisplayName("Minutos gratis (< 15)")
    class MinutosGratis {

        @ParameterizedTest(name = "{0} minutos con {1} cuesta 0")
        @CsvSource({
                "0, CAR, false",
                "14, CAR, false",
                "14, CAR, true",
                "0, MOTORCYCLE, false",
                "14, MOTORCYCLE, true",
                "0, PICKUP, false",
                "14, PICKUP, true"
        })
        void menosDeQuinceMinutosNoCobra(int minutes, String vehicleType, boolean weekend) {
            assertEquals(0, calculator.calculate(minutes, vehicleType, weekend));
        }
    }

    @Nested
    @DisplayName("Tarifa CAR (1200/h, tope 9600)")
    class TarifaCar {

        @ParameterizedTest(name = "{0} min, weekend={1} => {2}")
        @CsvSource({
                "15, false, 1200",
                "60, false, 1200",
                "61, false, 2400",
                "120, false, 2400",
                "121, false, 3600",
                "480, false, 9600",
                "481, false, 9600",
                "1440, false, 9600"
        })
        void tarifaDiaSemana(int minutes, boolean weekend, int expected) {
            assertEquals(expected, calculator.calculate(minutes, "CAR", weekend));
        }

        @ParameterizedTest(name = "{0} min, weekend=true => {1}")
        @CsvSource({
                "15, 1440",
                "60, 1440",
                "61, 2880",
                "480, 11520",
                "1440, 11520"
        })
        void tarifaFinDeSemanaIncluyeRecargo20PorCiento(int minutes, int expected) {
            assertEquals(expected, calculator.calculate(minutes, "CAR", true));
        }
    }

    @Nested
    @DisplayName("Tarifa MOTORCYCLE (600/h, tope 9600)")
    class TarifaMotorcycle {

        @ParameterizedTest(name = "{0} min, weekend={1} => {2}")
        @CsvSource({
                "15, false, 600",
                "60, false, 600",
                "61, false, 1200",
                "120, false, 1200",
                "121, false, 1800",
                "960, false, 9600",
                "961, false, 9600",
                "1440, false, 9600"
        })
        void tarifaDiaSemana(int minutes, boolean weekend, int expected) {
            assertEquals(expected, calculator.calculate(minutes, "MOTORCYCLE", weekend));
        }

        @ParameterizedTest(name = "{0} min, weekend=true => {1}")
        @CsvSource({
                "15, 720",
                "61, 1440",
                "960, 11520",
                "1440, 11520"
        })
        void tarifaFinDeSemanaIncluyeRecargo20PorCiento(int minutes, int expected) {
            assertEquals(expected, calculator.calculate(minutes, "MOTORCYCLE", true));
        }
    }

    @Nested
    @DisplayName("Tarifa PICKUP (1500/h, tope 12000)")
    class TarifaPickup {

        @ParameterizedTest(name = "{0} min, weekend={1} => {2}")
        @CsvSource({
                "15, false, 1500",
                "60, false, 1500",
                "61, false, 3000",
                "120, false, 3000",
                "121, false, 4500",
                "480, false, 12000",
                "481, false, 12000",
                "1440, false, 12000"
        })
        void tarifaDiaSemana(int minutes, boolean weekend, int expected) {
            assertEquals(expected, calculator.calculate(minutes, "PICKUP", weekend));
        }

        @ParameterizedTest(name = "{0} min, weekend=true => {1}")
        @CsvSource({
                "15, 1800",
                "61, 3600",
                "480, 14400",
                "1440, 14400"
        })
        void tarifaFinDeSemanaIncluyeRecargo20PorCiento(int minutes, int expected) {
            assertEquals(expected, calculator.calculate(minutes, "PICKUP", true));
        }
    }
}
