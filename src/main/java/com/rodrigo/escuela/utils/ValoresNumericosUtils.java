package com.rodrigo.escuela.utils;


import com.rodrigo.escuela.exceptions.DatoInvalidoException;

import java.math.BigDecimal;

public class ValoresNumericosUtils {

    public static  <N extends Number> void validarNumeroRequerido(N numero, String mensaje){
        if(numero == null)
            throw new DatoInvalidoException(mensaje);
    }

    public static void validarEnteroPositivo (Integer numero, String mensaje){

        validarNumeroRequerido(numero, mensaje);

        if (numero < 0)
            throw new DatoInvalidoException(mensaje);
    }

    public static void validarRangoBigDecimal(
            BigDecimal numero, BigDecimal min, BigDecimal max, String mensaje) {

        validarNumeroRequerido(numero, mensaje);

        if (numero.compareTo(min) < 0 || numero.compareTo(max) > 0)
            throw new DatoInvalidoException(mensaje);
    }

    public static void validarRangoEntero(
            Integer numero, Integer min, Integer max, String mensaje) {

        validarNumeroRequerido(numero, mensaje);

        if (numero < min || numero > max) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    public static void validarBigDecimalPositivo (BigDecimal numero, String mensaje){

        validarNumeroRequerido(numero, mensaje);

        if (numero.compareTo(BigDecimal.ZERO) < 0)
            throw new DatoInvalidoException(mensaje);
    }

    public static void validarEscalaBigDecimal(BigDecimal numero, Integer escala, String mensaje) {

        validarNumeroRequerido(numero, mensaje);

        if (numero.stripTrailingZeros().scale() > escala)
            throw new DatoInvalidoException(mensaje);
    }
}
