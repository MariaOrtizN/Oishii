package com.oishii.service;

import com.oishii.model.Usuario;
import java.io.IOException;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Servicio auxiliar para el epígrafe 5.1.g: opera sobre colecciones
 * polimórficas de {@link Usuario} y elementos exportables sin acoplarse a
 * implementaciones concretas ni a rutas de disco del servidor.
 */
public class InformePolimorficoService {

    private final GestorPolimorficoService gestorPolimorficoService;

    public InformePolimorficoService(GestorPolimorficoService gestorPolimorficoService) {
        this.gestorPolimorficoService = Objects.requireNonNull(
                gestorPolimorficoService,
                "gestorPolimorficoService no puede ser nulo"
        );
    }

    /**
     * Genera un resumen legible por clase y nivel de acceso a partir de una
     * colección polimórfica de {@link Usuario}.
     */
    public Map<String, String> generarResumenAccesos(List<Usuario> usuarios) {
        Map<String, String> resumen = new LinkedHashMap<>();
        if (usuarios == null || usuarios.isEmpty()) {
            return resumen;
        }

        Map<Usuario, Integer> niveles = gestorPolimorficoService.calcularNivelesAcceso(usuarios);

        for (Usuario usuario : usuarios) {
            if (usuario != null) {
                int nivel = niveles.getOrDefault(usuario, 0);
                String clave = usuario.getClass().getSimpleName() + ":" + nivel;
                String detalle = usuario.toString() + " | nivelAcceso=" + nivel;
                resumen.put(clave, detalle);
            }
        }
        return resumen;
    }

    /**
     * Filtra usuarios autorizados para una acción concreta usando
     * {@link GestorPolimorficoService#filtrarConPermiso(List, String)}.
     */
    public List<Usuario> obtenerUsuariosAutorizados(List<Usuario> usuarios, String accion) {
        if (usuarios == null || accion == null || accion.isBlank()) {
            return List.of();
        }
        return gestorPolimorficoService.filtrarConPermiso(usuarios, accion);
    }

    /**
     * Escribe en un {@link OutputStream} (por ejemplo, el flujo de respuesta al
     * cliente o un buffer en memoria para pruebas) el resumen de accesos.
     */
    public void exportarResumen(List<Usuario> usuarios, OutputStream salida) throws IOException {
        Objects.requireNonNull(salida, "salida no puede ser nula");
        Map<String, String> resumen = generarResumenAccesos(usuarios);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : resumen.entrySet()) {
            sb.append(entry.getKey()).append(" -> ").append(entry.getValue()).append(System.lineSeparator());
        }
        salida.write(sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    // TODO tras mergear PR #27:
    // - Añadir sobrecarga/método para colecciones polimórficas Exportable cuando
    //   se confirme el paquete y la firma final exportar(OutputStream).
    // - Sustituir String accion por el enum de acciones cuando se abra/cierre la issue aparte.
}
