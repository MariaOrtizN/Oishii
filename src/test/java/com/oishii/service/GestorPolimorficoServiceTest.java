package com.oishii.service;

import com.oishii.model.ChefCreador;
import com.oishii.model.UsuarioEstandar;
import com.oishii.model.UsuarioPlus;
import com.oishii.model.Usuario;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GestorPolimorficoServiceTest {

    private GestorPolimorficoService service;
    private UsuarioEstandar estandar;
    private UsuarioPlus plus;
    private ChefCreador chef;

    @BeforeEach
    void setUp() {
        service = new GestorPolimorficoService();
        estandar = new UsuarioEstandar ("Ana", "ana@oishii.com", "hash1", "totp1", "rec1");
        plus = new UsuarioPlus ("Luis", "luis@oishii.com", "hash2", "totp2", "rec2");
        chef = new ChefCreador ("Laura", "laura@oishii.com", "hash3", "totp3", "rec3");
    }

    @Test
    @DisplayName("calcularNivelesAcceso con lista vacía devuelve mapa vacío")
    void calcularNivelesAcceso_listaVacia_devuelveVacio() {
        Map<Usuario, Integer> niveles = service.calcularNivelesAcceso(Collections.emptyList());
        assertNotNull(niveles);
        assertTrue(niveles.isEmpty());
    }
    
    @Test
    @DisplayName("calcularNivelesAcceso con subclases reales devuelve niveles 1, 2 y 3")
    void calcularNivelesAcceso_subclasesReales_devuelveNivelesCorrectos() {
        List<Usuario> usuarios = List.of(estandar, plus, chef);
        
        Map<Usuario, Integer> niveles = service.calcularNivelesAcceso(usuarios);
        
        assertEquals(3, niveles.size());
        assertEquals(1, niveles.get(estandar));
        assertEquals(2, niveles.get(plus));
        assertEquals(3, niveles.get(chef));
        
    }
    
    @Test
    @DisplayName("filtrarConPermiso con lista vacía devuelve lista vacía")
    void filtrarConPermiso_listaVacia_devuelveVacio() {
        List<Usuario> filtrados = service.filtrarConPermiso(Collections.emptyList(), "LEER");
        assertNotNull(filtrados);
        assertTrue(filtrados.isEmpty());
    }

    @Test
    @DisplayName("calcularNivelesAcceso ignora elementos null dentro de la lista")
    void calcularNivelesAcceso_conElementosNull_ignoraNulos() {
        List<Usuario> usuarios = Arrays.asList(estandar, null, chef, null);
        
        Map<Usuario, Integer> niveles = service.calcularNivelesAcceso (usuarios);
        
        assertEquals(2, niveles.size());
        assertEquals(1, niveles.get(estandar));
        assertEquals(3, niveles.get(chef));
    }
    
    @Test
    @DisplayName("calcularNivelesAcceso con null lanza excepción controlada")
    void calcularNivelesAcceso_null_controlado() {
        assertThrows(IllegalArgumentException.class, () -> service.calcularNivelesAcceso(null));
    }
    
    @Test
    @DisplayName("filtrarConPermiso con lista null lanza excepción controlada")
    void filtrarConPermiso_listaNull_controlado(){
        List<Usuario> usuarios = List.of(estandar, plus, chef);
        
        assertTrue(service.filtrarConPermiso(usuarios, null).isEmpty());
        assertTrue(service.filtrarConPermiso(usuarios, "  ").isEmpty());
    }
    
    @Test
    @DisplayName("filtrarConPermiso filtra solo usuarios autorizados e ignora nulos")
    void filtrarConPermiso_filtraAutorizados() {
        Usuario autorizado = new Usuario ("Admin", "admin@oishii.com", "hash4", "totp4", "rec4"){
            @Override
            public int calcularNivelAcceso(){
                return 99;
            }
            
            @Override
            public boolean validarPermisos (String accion) {
                return "PUBLICAR".equals(accion);
            }
        };
        
        List<Usuario> usuarios = Arrays.asList(estandar, null, autorizado, chef);
        List<Usuario> filtrados = service.filtrarConPermiso(usuarios, "PUBLICAR");
        
        assertEquals(1, filtrados.size());
        assertSame(autorizado, filtrados.get(0));
              
    }
    

}
