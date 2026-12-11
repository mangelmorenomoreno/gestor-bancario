package com.gestorbancario.clientes.domain.model;

import com.gestorbancario.clientes.domain.enums.Genero;

import java.util.Objects;

public class Persona {

    private final Long id;
    private final String nombre;
    private final Genero genero;
    private final int edad;
    private final String identificacion;
    private final String direccion;
    private final String telefono;

    public Persona(Long id, String nombre, Genero genero, int edad,
                   String identificacion, String direccion, String telefono) {

        if (edad < 0) {
            throw new IllegalArgumentException("La edad no puede ser negativa");
        }

        this.id = id;
        this.nombre = validarTexto(nombre, "nombre", 120);
        this.genero = Objects.requireNonNull(genero, "El género es obligatorio");
        this.edad = edad;
        this.identificacion = validarTexto(identificacion, "identificación", 30);
        this.direccion = validarTexto(direccion, "dirección", 200);
        this.telefono = validarTexto(telefono, "teléfono", 30);

    }

    protected static String validarTexto(String valor, String campo, int longitud) {

        if (valor == null || valor.isBlank() || valor.strip().length() > longitud) {
            throw new IllegalArgumentException("Valor inválido para " + campo);
        }

        return valor.strip();

    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Genero getGenero() {
        return genero;
    }

    public int getEdad() {
        return edad;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

}
