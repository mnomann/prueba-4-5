package cl.ufro.isoft.parking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Pruebas de AgreementDiscount")
class AgreementDiscountTest {

    private AgreementDiscount discount;

    @BeforeEach
    void setUp() {
        discount = new AgreementDiscount();
    }

    @ParameterizedTest(name = "fee={0}, agreement={1}, purchases={2} => {3}")
    @CsvSource({
            "2400, STUDENT, 0, 1680",
            "2400, STAFF, 0, 1200",
            "1200, STAFF, 0, 600",
            "1, STUDENT, 0, 0",
            "1, STAFF, 0, 0",
            "3, STUDENT, 0, 2",
            "0, STUDENT, 0, 0",
            "0, STAFF, 0, 0"
    })
    void descuentoPorConvenio(int fee, String agreement, int purchases, int expected) {
        assertEquals(expected, discount.apply(fee, agreement, purchases));
    }

    @ParameterizedTest(name = "fee={0}, agreement={1}, purchases={2} => {3}")
    @CsvSource({
            "2400, , 20000, 1400",
            "2400, , 19999, 2400",
            "2400, STUDENT, 19999, 1680",
            "2400, STUDENT, 20000, 680",
            "2400, STAFF, 20000, 200",
            "2400, STAFF, 25000, 200",
            "1200, STAFF, 25000, 0",
            "500, , 20000, 0",
            "1000, , 20000, 0",
            "1001, , 20000, 1"
    })
    void descuentoPorComprasAplicadoDespuesDelConvenio(int fee, String agreement,
                                                       int purchases, int expected) {
        assertEquals(expected, discount.apply(fee, agreement, purchases));
    }

    @Test
    @DisplayName("sin convenio no aplica descuento por convenio")
    void convenioNuloNoAplicaDescuento() {
        assertEquals(2400, discount.apply(2400, null, 0));
        assertEquals(1400, discount.apply(2400, null, 20000));
    }

    @Test
    @DisplayName("convenio vacio se comporta como sin convenio")
    void convenioVacioNoAplicaDescuento() {
        assertEquals(2400, discount.apply(2400, "", 0));
        assertEquals(1400, discount.apply(2400, "", 20000));
    }

    @Test
    @DisplayName("monto final nunca es negativo")
    void montoFinalNuncaEsNegativo() {
        assertEquals(0, discount.apply(500, "STAFF", 20000));
        assertEquals(0, discount.apply(0, "STUDENT", 20000));
    }

    @ParameterizedTest(name = "convenio desconocid")
    @org.junit.jupiter.params.provider.ValueSource(strings = {"TEACHER", "student", "STAFF ", " STUDENT", "UNKNOWN"})
    void convenioDesconocidoLanzaExcepcion(String agreement) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discount.apply(1000, agreement, 0));
        assertEquals("Agreement without barrier", exception.getMessage());
    }

    @Test
    @DisplayName("tarifa negativa")
    void tarifaNegativaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> discount.apply(-1, null, 0));
        assertThrows(IllegalArgumentException.class,
                () -> discount.apply(-1, "STUDENT", 20000));
    }

    @Test
    @DisplayName("monto de compras negativo ")
    void comprasNegativasLanzanExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> discount.apply(1000, null, -1));
        assertThrows(IllegalArgumentException.class,
                () -> discount.apply(1000, "STAFF", -20000));
    }
}
