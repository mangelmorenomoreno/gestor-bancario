package com.gestorbancario.clientes.infrastructure.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClaveDataProviderTest {

    private final ClaveDataProvider dataProvider = new ClaveDataProvider(new BCryptPasswordEncoder());

    @Test
    void debeGuardarHashEnLugarDeClaveOriginal() {

        String hash = dataProvider.encode("1234");

        assertThat(hash).isNotEqualTo("1234");
        assertThat(hash).hasSize(60);
        assertThat(dataProvider.matches("1234", hash)).isTrue();
        assertThat(dataProvider.matches("5678", hash)).isFalse();

    }

    @Test
    void debeGenerarHashesDistintosParaLaMismaClave() {

        String primero = dataProvider.encode("1234");
        String segundo = dataProvider.encode("1234");

        assertThat(primero).isNotEqualTo(segundo);
        assertThat(dataProvider.matches("1234", primero)).isTrue();
        assertThat(dataProvider.matches("1234", segundo)).isTrue();

    }

    @Test
    void noDebeModificarLosEspaciosDeLaClave() {

        String hash = dataProvider.encode(" 1234 ");

        assertThat(dataProvider.matches(" 1234 ", hash)).isTrue();
        assertThat(dataProvider.matches("1234", hash)).isFalse();

    }

    @Test
    void noDebeAceptarClavesVacias() {

        assertThatThrownBy(() -> dataProvider.encode(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> dataProvider.encode("  ")).isInstanceOf(IllegalArgumentException.class);
        assertThat(dataProvider.matches("", "hash")).isFalse();

    }

    @Test
    void noDebeTruncarClavesQueSuperenElLimiteDeBCrypt() {

        String clave = "á".repeat(37);

        assertThatThrownBy(() -> dataProvider.encode(clave)).isInstanceOf(IllegalArgumentException.class);
        assertThat(dataProvider.matches(clave, "hash")).isFalse();

    }

}
