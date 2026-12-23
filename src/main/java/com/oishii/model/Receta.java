package com.oishii.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Receta de cocina con sus ingredientes y etiquetas. Puede ser privada (solo
 * la ve su autor) o pública, y se puede exportar a texto.
 */
@Entity
@Table(name = "receta")
public class Receta extends EntidadBase implements Exportable {

    /** Título de la receta. */
    @Column(nullable = false)
    private String titulo;

    /** Descripción breve. */
    @Column(length = 2000)
    private String descripcion;

    /** Pasos de la preparación. */
    @Column(length = 10000)
    private String pasos;

    /** Tiempo de preparación en minutos. */
    @Column(name = "tiempo_min")
    private int tiempoMin;

    /** Número de raciones para las que están pensadas las cantidades. */
    private int raciones;

    /** Calorías por ración. */
    private int calorias;

    /** Dificultad, guardada como texto. */
    @Enumerated(EnumType.STRING)
    private Dificultad dificultad;

    /** Imagen de la receta. */
    @Lob
    private byte[] imagen;

    /** {@code true} si la receta es visible para otros usuarios. */
    private boolean publica;

    /** Última vez que se preparó la receta. */
    @Column(name = "ultima_preparacion")
    private LocalDate ultimaPreparacion;

    /** Usuario que creó la receta. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    /** Líneas de ingredientes. Si se borra la receta, se borran también. */
    @OneToMany(mappedBy = "receta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecetaIngrediente> ingredientes = new ArrayList<>();

    /** Etiquetas de la receta. Cada etiqueta puede estar en varias recetas. */
    @ManyToMany
    @JoinTable(name = "receta_etiqueta",
            joinColumns = @JoinColumn(name = "receta_id"),
            inverseJoinColumns = @JoinColumn(name = "etiqueta_id"))
    private Set<Etiqueta> etiquetas = new HashSet<>();

    /**
     * Constructor vacío exigido por Hibernate.
     */
    protected Receta() {
        super();
    }

    /**
     * Crea una receta privada y sin ingredientes.
     *
     * @param titulo título de la receta
     * @param descripcion descripción breve
     * @param pasos pasos de la preparación
     * @param tiempoMin tiempo de preparación en minutos
     * @param raciones raciones para las que están pensadas las cantidades
     * @param calorias calorías por ración
     * @param dificultad dificultad de la receta
     * @param autor usuario que la crea
     */
    public Receta(String titulo, String descripcion, String pasos, int tiempoMin,
            int raciones, int calorias, Dificultad dificultad, Usuario autor) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.pasos = pasos;
        this.tiempoMin = tiempoMin;
        this.raciones = raciones;
        this.calorias = calorias;
        this.dificultad = dificultad;
        this.autor = autor;
    }

    /**
     * Añade una línea de ingrediente a la receta.
     *
     * @param i ingrediente que se añade
     * @param cantidad cantidad del ingrediente
     * @param unidad unidad de medida (por ejemplo, "g" o "ml")
     */
    public void agregarIngrediente(Ingrediente i, double cantidad, String unidad) {
        this.ingredientes.add(new RecetaIngrediente(this, i, cantidad, unidad));
    }

    /**
     * Recalcula las cantidades para otro número de comensales con una regla de
     * tres sobre las raciones. No modifica la receta: devuelve líneas nuevas.
     *
     * @param comensales número de comensales
     * @return las líneas de ingredientes con las cantidades ajustadas
     * @throws IllegalArgumentException si los comensales o las raciones no son
     *         mayores que 0
     */
    public List<RecetaIngrediente> ajustarCantidades(int comensales) {
        if (comensales <= 0 || raciones <= 0) {
            throw new IllegalArgumentException("Comensales y raciones deben ser mayores que 0");
        }
        double factor = (double) comensales / raciones;

        List<RecetaIngrediente> ajustadas = new ArrayList<>();
        for (RecetaIngrediente linea : ingredientes) {
            ajustadas.add(new RecetaIngrediente(this, linea.getIngrediente(), linea.getCantidad() * factor, linea.getUnidad()));
        }
        return ajustadas;
    }

    /**
     * Indica si la receta lleva tiempo sin prepararse. Se cuenta desde la última
     * preparación o, si nunca se ha preparado, desde su creación.
     *
     * @param dias días que deben haberse superado para considerarla olvidada
     * @return {@code true} si han pasado más de {@code dias} días
     */
    public boolean esOlvidada(int dias) {
        if(ultimaPreparacion == null){
            return fechaCreacion.toLocalDate().isBefore(LocalDate.now().minusDays(dias));
        }
        return ultimaPreparacion.isBefore(LocalDate.now().minusDays(dias));
    }


    /**
     * Escribe la receta como texto en UTF-8: título, datos básicos,
     * ingredientes y pasos. No cierra el flujo: lo hace quien lo abrió.
     *
     * @param salida flujo de salida de destino
     * @throws IOException si falla la escritura
     */
    @Override
    public void exportar(OutputStream salida) throws IOException {
        Writer escritor = new OutputStreamWriter(salida, StandardCharsets.UTF_8);
        escritor.write(titulo + "\n");
        escritor.write("Dificultad: " + dificultad + " | Tiempo: " + tiempoMin
                + " min | Raciones: " + raciones + "\n\n");
        escritor.write("Ingredientes:\n");
        for (RecetaIngrediente linea : ingredientes) {
            escritor.write("- " + formatearCantidad(linea.getCantidad()) + " "
                    + linea.getUnidad() + " " + linea.getIngrediente().getNombre() + "\n");
        }
        escritor.write("\nPasos:\n" + pasos + "\n");
        escritor.flush();
    }

    /**
     * Da formato a una cantidad: sin decimales si es entera, con dos si no.
     *
     * @param cantidad cantidad a formatear
     * @return el texto de la cantidad
     */
    private String formatearCantidad(double cantidad) {
        if (cantidad == Math.rint(cantidad)) {
            return String.valueOf((long) cantidad);
        }
        return String.format(Locale.ROOT, "%.2f", cantidad);
    }

    /**
     * @return el título de la receta
     */
    public String getTitulo() {
        return titulo;
    }

    /**
     * Cambia la visibilidad de la receta. Es de paquete: solo lo usa el
     * modelo, por ejemplo {@link ChefCreador#publicarReceta(Receta)}.
     *
     * @param publica {@code true} para hacerla visible a otros usuarios
     */
    void setPublica(boolean publica) {
        this.publica = publica;
    }

    /**
     * @return una descripción corta de la receta
     */
    @Override
    public String toString() {
        return "Receta{id=" + id + ", titulo=" + titulo + "}";
    }

    /**
     * @return la descripción
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * @return los pasos
     */
    public String getPasos() {
        return pasos;
    }

    /**
     * @return el tiempo en minutos
     */
    public int getTiempoMin() {
        return tiempoMin;
    }

    /**
     * @return las raciones
     */
    public int getRaciones() {
        return raciones;
    }

    /**
     * @return las calorías por ración
     */
    public int getCalorias() {
        return calorias;
    }

    /**
     * @return la dificultad
     */
    public Dificultad getDificultad() {
        return dificultad;
    }

    /**
     * @return la imagen
     */
    public byte[] getImagen() {
        return imagen;
    }

    /**
     * @return {@code true} si la receta es pública
     */
    public boolean isPublica() {
        return publica;
    }

    /**
     * @return la última vez que se preparó
     */
    public LocalDate getUltimaPreparacion() {
        return ultimaPreparacion;
    }

    /**
     * @return el autor
     */
    public Usuario getAutor() {
        return autor;
    }

    /**
     * @return las líneas de ingredientes
     */
    public List<RecetaIngrediente> getIngredientes() {
        return ingredientes;
    }

    /**
     * @return las etiquetas
     */
    public Set<Etiqueta> getEtiquetas() {
        return etiquetas;
    }
}
