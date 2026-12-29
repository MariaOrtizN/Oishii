package com.oishii.service;

import com.oishii.model.Usuario;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio para operar sobre colecciones polimórficas de {@link Ususario}.
 */

public class GestorPolimorficoService {
   
    /*
     *Calcula el nivel de acceso de cada usuario invocando polimórficamente
     * {@link Usuario#calcularNivelAcceso()}.
     *
     * @param usuarios lista de usuarios (no puede ser nula
     * @return mapa con cada usuario no nulo y su nivel de acceso
     */
    
    public Map<Usuario, Integer> calcularNivelesAcceso (List <Usuario> usuarios) {
        if (usuarios == null){
            throw new IllegalArgumentException("La lista de usuarios no puede estar vacía");
        }
        Map<Usuario, Integer> niveles = new LinkedHashMap<>();
        for (Usuario usuario : usuarios) {
            if (usuario != null){
                niveles.put(usuario, usuario.calcularNivelAcceso());
            }
        }
        return niveles;
    }
    /**
     * Filtra los usuarios que tienen permiso para una acción concreta
     * mediante {@link Usuario#validarPermisos(String)}.
     * 
     * @param usuarios lista de usuarios (no puedes ser nula)
     * @param accion nombre de la acción a comprobar
     * @return lista con los usuarios autorizados
     */
    public List<Usuario> filtrarConPermiso(List<Usuario> usuarios, String accion){
        if (usuarios == null){
            throw new IllegalArgumentException("La lista de usuarios no puede ser nula");
        }
        if (accion == null || accion.isBlank()){
            return List.of();
        }
        List<Usuario> autorizados = new ArrayList<>();
        for (Usuario usuario : usuarios){
            if (usuario != null && usuario.validarPermisos(accion)){
                autorizados.add(usuario);
            }
        }
        return autorizados;
    }
    
    
    
    
    
}
