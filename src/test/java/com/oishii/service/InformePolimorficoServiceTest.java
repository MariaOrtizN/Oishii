package com.oishii.service;

import com.oishii.model.ChefCreador;
import com.oishii.model.Usuario;
import com.oishii.model.UsuarioEstandar;
import com.oishii.model.UsuarioPlus;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit .jupiter.api.Assertions.*;

public class InformePolimorficoServiceTest {
    
    private InformePolimorficoService informeService;
    private UsuarioEstandar estandar;
    private UsuarioPlus plus;
    private ChefCreador chef;
    
    @BeforeEach
    void setUp() {
        informeService = new InformePolimorficoService (new GestorPolimorficoService());
        estandar = new UsuarioEstandar ("Ana", "ana@oishii.com", "hash1", "totp1", "rec1");
        plus = new UsuarioPlus ("Luis", "luis@oishii.com", "hash2", "totp2", "rec2");
        chef = new ChefCreador("Laura", "laura@oishii.com", "hash3", "totp3", "rec3");
    }
    
    @Test
    @DisplayName("Constructur con GestorPolimorficoService null lanza NullPonterException")
    void constructor_gestorNull_lanzaExcepvion() {
        assertThrows(NullPointerException.class, () -> new InformePolimorficoService(null));
    }
    
    @Test
    @DisplayName("generarResumenAccesos con lista null o vacía devuelve mapa vacío")
    void generarResumenAccesos_listaNull0Vacia_devuelveVacio(){
        assertTrue(informeService.generarResumenAccesos(null).isEmpty());
        assertTrue(informeService.generarResumenAccesos(Collections.emptyList()).isEmpty());
    }
    
    @Test
    @DisplayName("generarResumenAccesos genera resumen por clase y nivel ignorando nulos")
    void generarResumenAccesos_subclasesReales_generaResumenCorrecto() {
        List<Usuario> usuarios = Arrays.asList(estandar, null, plus, chef);
        
        Map<String, String> resumen = informeService.generarResumenAccesos(usuarios);
        
        assertEquals(3, resumen.size());
        assertNotNull(resumen.get("UsuarioEstandar:1"), () -> "Claves reales: " + resumen.keySet());
        assertNotNull(resumen.get("UsuarioPlus:2"), () -> "Claves reales: " + resumen.keySet());
        assertNotNull(resumen.get("ChefCreador:3"), () -> "Claves reales: " + resumen.keySet());
        assertTrue(resumen.get("UsuarioEstandar:1").contains("nivelAcceso=1"));
        assertTrue(resumen.get("UsuarioPlus:2").contains("nivelAcceso=2"));
        assertTrue(resumen.get("ChefCreador:3").contains("nivelAcceso=3"));
    }
    
    @Test
    @DisplayName("obtenerUsuariosAutorizados con entradas inválidas devuelve lista vacía")
    void obtenerUsuariosAutorizados_entradasInvalidas_devuelveVacio() {
        List<Usuario> usuarios = List.of(estandar, plus, chef);
        
        assertTrue(informeService.obtenerUsuariosAutorizados(null, "LEER").isEmpty());
        assertTrue(informeService.obtenerUsuariosAutorizados(usuarios, null).isEmpty());
        assertTrue(informeService.obtenerUsuariosAutorizados(usuarios,"  ").isEmpty());
    }
    
    @Test
    @DisplayName("obtenerUsuariosAutorizados filtra solo los usuarios con permiso")
    void obtenerUsuariosAutorizados_filtraAutorizados() {
        Usuario autorizado = new Usuario("Admin", "admin@oishii.com", "hash4", "totp4", "rec4") {
            @Override
            public int calcularNivelAcceso() {
                return 99;
            }
            
            @Override
            public boolean validarPermisos(String accion) {
                return "EXPORTAR".equals(accion);
            }
        };
        
        List<Usuario> filtrados = informeService.obtenerUsuariosAutorizados(
                Arrays.asList(estandar, autorizado, chef), "EXPORTAR"
        );
        
        assertEquals(1, filtrados.size());
        assertSame(autorizado, filtrados.get(0));        
    }
    
    @Test
    @DisplayName("exportarResumen con salida null lanza NullPonterException")
    void exportarResumen_salidaNull_lanzaExcepcion() {
        assertThrows(NullPointerException.class,
                () -> informeService.exportarResumen(List.of(estandar), null));
    }
    
    @Test
    @DisplayName("exportarResumen escribe en el OutputStream el resumen formateado en UTFF-8")
    void exportarResumen_escribeContenidoEnSream() throws IOException {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        
        informeService.exportarResumen(List.of(estandar,chef), salida);
        String contenido = salida.toString(StandardCharsets.UTF_8);
        
        
        assertTrue(contenido.contains("UsuarioEstandar:1 -> "));
        assertTrue(contenido.contains("ChefCreador:3 -> "));
        assertTrue(contenido.contains("nivelAcceso=1"));
        assertTrue(contenido.contains("nivelAcceso=3"));
        
        
    }
    
    
    
    
    
    
    
}
