package com.rodrigo.escuela.utils;

import com.rodrigo.escuela.exceptions.DatoInvalidoException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class StringCustomUtils {

    private static final DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String localDateString(LocalDate fecha){
        return fecha == null ? null : fecha.format(formato);
    }

    public static void validarTelefono(String telefono, String mensaje) {

        validarNoVacio(telefono, mensaje);

        if (!telefono.matches("^[0-9]{10}$")) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    public static void validarFormatoHora(String hora, String mensaje) {

        validarNoVacio(hora, mensaje);

        if (!hora.matches("^([01][0-9]|2[0-3]):[0-5][0-9]$")) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    public static void validarFormatoPeriodo(String periodo, String mensaje) {

        validarNoVacio(periodo, mensaje);

        if (!periodo.matches("^\\d{4}-(0[1-9]|1[0-2])$")) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    public static void validarEmail(String email, String mensaje) {

        validarTamanio(email, 5, 100, mensaje);

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    public static <T> void validarNoVacio(T texto, String mensaje){
        if (texto == null)
            throw new DatoInvalidoException(mensaje);
    }

    public static void validarTamanio(String texto, Integer min, Integer max, String mensaje){

        validarNoVacio(texto, mensaje);

        if(texto.length() < min || texto.length() > max)
            throw new DatoInvalidoException(mensaje);
    }

    public static String normalizarTexto(String texto){
        return texto.toLowerCase()
                .replace("á", "a").replace("é","e")
                .replace("í", "i").replace("ó","o")
                .replace("ú", "u").replace("ü","u")
                .replace("ñ", "n");
    }
}
