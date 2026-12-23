package com.oishii.model;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Menú de una semana de un usuario. Agrupa sus comidas planificadas para
 * mostrarlas o exportarlas. Se construye en el momento: no hereda de
 * {@link EntidadBase} ni se guarda en la base de datos.
 */
public class MenuSemanal implements Exportable {

    /** Usuario al que pertenece el menú. */
    private Usuario usuario;

    /** Primer día de la semana del menú. */
    private LocalDate inicioSemana;

    /** Comidas planificadas de la semana. */
    private List<Planificacion> comidas = new ArrayList<>();

    /**
     * Crea el menú de una semana.
     *
     * @param usuario usuario al que pertenece el menú
     * @param inicioSemana primer día de la semana
     * @param comidas comidas planificadas de esa semana
     */
    public MenuSemanal(Usuario usuario, LocalDate inicioSemana,
            List<Planificacion> comidas) {
        this.usuario = usuario;
        this.inicioSemana = inicioSemana;
        this.comidas = comidas;
    }

    /**
     * Escribe el menú como texto en UTF-8, con las comidas agrupadas por día y
     * ordenadas por momento del día. No cierra el flujo: lo hace quien lo abrió.
     *
     * @param salida flujo de salida de destino
     * @throws IOException si falla la escritura
     */
    @Override
    public void exportar(OutputStream salida) throws IOException {
        Writer escritor = new OutputStreamWriter(salida, StandardCharsets.UTF_8);
        escritor.write("Menú semanal de " + usuario.nombre + "\n");
        escritor.write("Semana del " + inicioSemana + "\n");

        List<Planificacion> ordenadas = new ArrayList<>(comidas);
        ordenadas.sort(Comparator.comparing(Planificacion::getFecha)
                .thenComparing(Planificacion::getComida));

        LocalDate diaActual = null;
        for (Planificacion p : ordenadas) {
            if (!p.getFecha().equals(diaActual)) {
                diaActual = p.getFecha();
                escritor.write("\n" + diaActual + "\n");
            }
            escritor.write("  " + p.getComida() + ": " + p.getReceta().getTitulo() + "\n");
        }
        escritor.flush();
    }

    /**
     * @return el usuario
     */
    public Usuario getUsuario() {
        return usuario;
    }

    /**
     * @return el primer día de la semana
     */
    public LocalDate getInicioSemana() {
        return inicioSemana;
    }

    /**
     * @return las comidas planificadas
     */
    public List<Planificacion> getComidas() {
        return comidas;
    }
}
