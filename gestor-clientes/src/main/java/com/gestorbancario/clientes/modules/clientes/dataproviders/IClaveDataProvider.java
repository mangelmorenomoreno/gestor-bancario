package com.gestorbancario.clientes.modules.clientes.dataproviders;

public interface IClaveDataProvider {

    String encode(String clave);

    boolean matches(String clave, String claveHash);

}
