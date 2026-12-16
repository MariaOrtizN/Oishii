package com.oishii.interfaces;

import java.io.IOException;

/**
 * Contrato para componentes capaces de exportar información de dominio
 * (como menús semanales o listas de la compra) hacia un formato o destino.
 *
 * @param <T> tipo de los datos a exportar.
 * @param <R> tipo del resultado o destino generado tras la exportación
 *            (por ejemplo, {@link java.nio.file.Path} o {@link String}).
 */
public interface Exportable<T, R> {

    /**
     * Exporta los datos proporcionados según el formato o destino indicado.
     *
     * @param datos   contenido o estructura a exportar; no debe ser {@code null}.
     * @param destino identificador de formato, ruta o destino de salida.
     * @return resultado o referencia del elemento exportado.
     * @throws IllegalArgumentException si {@code datos} es {@code null}.
     * @throws IOException              si ocurre un error de entrada/salida durante la exportación.
     */
    R exportar(T datos, String destino) throws IOException;
}
