package kimosense.demo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class AlertaTest {

    private Alerta alerta;

    @BeforeEach
    public void setUp() {
        alerta = new Alerta();
    }

    @Test
    @DisplayName("Una alerta creada sin parametros tiene los campos vacios y no esta leida")
    public void alerta_ConstructorVacio_CamposPorDefecto() {
        // Arrange (alerta creada en setUp)

        // Act
        Long id = alerta.getId();
        String tipo = alerta.getTipo();
        String mensaje = alerta.getMensaje();
        double umbral = alerta.getUmbralSuperado();
        LocalDateTime fecha = alerta.getFechaEmision();
        boolean leida = alerta.isLeida();
        Long impactoId = alerta.getImpactoId();

        // Assert
        assertNull(id);
        assertNull(tipo);
        assertNull(mensaje);
        assertEquals(0.0, umbral);
        assertNull(fecha);
        assertFalse(leida);
        assertNull(impactoId);
    }

    @Test
    @DisplayName("El constructor con parametros guarda tipo, mensaje, umbral e impacto")
    public void alerta_ConstructorConParametros_GuardaLosDatos() {
        // Act
        Alerta creada = new Alerta("FUERZA", "Impacto de 900 N", 800.0, 1L);

        // Assert
        assertEquals("FUERZA", creada.getTipo());
        assertEquals("Impacto de 900 N", creada.getMensaje());
        assertEquals(800.0, creada.getUmbralSuperado());
        assertEquals(1L, creada.getImpactoId());
        assertFalse(creada.isLeida());
        assertNull(creada.getFechaEmision());
    }

    @Test
    @DisplayName("El id se guarda y se obtiene correctamente")
    public void id_SetId_GetIdDevuelveElMismo() {
        // Act
        alerta.setId(7L);

        // Assert
        assertEquals(7L, alerta.getId());
    }

    @Test
    @DisplayName("El tipo se guarda y se obtiene correctamente")
    public void tipo_SetTipo_GetTipoDevuelveElMismo() {
        // Act
        alerta.setTipo("FRECUENCIA");

        // Assert
        assertEquals("FRECUENCIA", alerta.getTipo());
    }

    @Test
    @DisplayName("El mensaje se guarda y se obtiene correctamente")
    public void mensaje_SetMensaje_GetMensajeDevuelveElMismo() {
        // Act
        alerta.setMensaje("Demasiados impactos seguidos");

        // Assert
        assertEquals("Demasiados impactos seguidos", alerta.getMensaje());
    }

    @Test
    @DisplayName("El umbral superado se guarda y se obtiene correctamente")
    public void umbralSuperado_SetUmbral_GetUmbralDevuelveElMismo() {
        // Act
        alerta.setUmbralSuperado(650.5);

        // Assert
        assertEquals(650.5, alerta.getUmbralSuperado());
    }

    @Test
    @DisplayName("La fecha de emision se guarda y se obtiene correctamente")
    public void fechaEmision_SetFecha_GetFechaDevuelveLaMisma() {
        // Arrange
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 10, 22, 0);

        // Act
        alerta.setFechaEmision(fecha);

        // Assert
        assertEquals(fecha, alerta.getFechaEmision());
    }

    @Test
    @DisplayName("Se puede marcar la alerta como leida")
    public void leida_SetLeidaTrue_IsLeidaDevuelveTrue() {
        // Act
        alerta.setLeida(true);

        // Assert
        assertTrue(alerta.isLeida());
    }

    @Test
    @DisplayName("El impacto asociado se guarda y se obtiene correctamente")
    public void impactoId_SetImpactoId_GetImpactoIdDevuelveElMismo() {
        // Act
        alerta.setImpactoId(4L);

        // Assert
        assertEquals(4L, alerta.getImpactoId());
    }
}
