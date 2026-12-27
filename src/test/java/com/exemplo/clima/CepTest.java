package com.exemplo.clima;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.exemplo.clima.externo.Cep;
import org.junit.jupiter.api.Test;

class CepTest {

    @Test
    void aceitaComESemHifen() {
        assertEquals("01001000", Cep.normalizar("01001-000"));
        assertEquals("01001000", Cep.normalizar(" 01001000 "));
    }

    @Test
    void recusaValoresInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> Cep.normalizar(null));
        assertThrows(IllegalArgumentException.class, () -> Cep.normalizar("123"));
        assertThrows(IllegalArgumentException.class, () -> Cep.normalizar("0100100a"));
    }
}
