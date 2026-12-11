package com.gestorbancario.clientes.infrastructure.security;

import com.gestorbancario.clientes.modules.clientes.dataproviders.IClaveDataProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class ClaveDataProvider implements IClaveDataProvider {

    private final PasswordEncoder passwordEncoder;

    @Override
    public String encode(String clave) {

        if (!esValida(clave)) {
            throw new IllegalArgumentException("La contraseña debe tener entre 1 y 72 bytes");
        }

        return passwordEncoder.encode(clave);

    }

    @Override
    public boolean matches(String clave, String claveHash) {

        if (!esValida(clave) || claveHash == null || claveHash.isBlank()) {
            return false;
        }

        return passwordEncoder.matches(clave, claveHash);

    }

    private boolean esValida(String clave) {

        return clave != null && !clave.isBlank()
                && clave.getBytes(StandardCharsets.UTF_8).length <= 72;

    }

}
