package com.oishii.model;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Contrato para elementos del modelo que pueden exportarse a un flujo de salida.
 */
public interface Exportable {

    /**
     * Escribe la representación exportable en el flujo indicado para que el
     * cliente decida su destino final.
     *
     * @param salida flujo de salida de destino
     * @throws IOException si ocurre un error al escribir en el flujo
     */
    void exportar(OutputStream salida) throws IOException;
}
