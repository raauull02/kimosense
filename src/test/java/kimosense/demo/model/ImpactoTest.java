package kimosense.demo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class ImpactoTest {

    private Impacto impacto;

    @BeforeEach
    public void setUp() {
        impacto = new Impacto();
    }

    @Test
    @DisplayName("Un impacto creado sin parametros tiene todos los campos vacios")
    public void impacto_ConstructorVacio_CamposPorDefecto() {
        // Arrange (impacto creado en setUp)

        // Act
        Long id = impacto.getId();
        String deportista = impacto.getDeportista();
        double fuerza = impacto.getFuerza();
        String zona = impacto.getZonaCuerpo();
        LocalDateTime instante = impacto.getInstante();

        // Assert
        assertNull(id);
        assertNull(deportista);
        assertEquals(0.0, fuerza);
        assertNull(zona);
        assertNull(instante);
    }

    @Test
    @DisplayName("El constructor con parametros guarda deportista, fuerza, zona e instante")
    public void impacto_ConstructorConParametros_GuardaLosDatos() {
        // Arrange
        LocalDateTime instante = LocalDateTime.of(2026, 12, 10, 10, 30);

        // Act
        Impacto creado = new Impacto("Carlos Ruiz", 950.5, "hombro", instante);

        // Assert
        assertEquals("Carlos Ruiz", creado.getDeportista());
        assertEquals(950.5, creado.getFuerza());
        assertEquals("hombro", creado.getZonaCuerpo());
        assertEquals(instante, creado.getInstante());
        assertNull(creado.getId());
    }

    @Test
    @DisplayName("El id se guarda y se obtiene correctamente")
    public void id_SetId_GetIdDevuelveElMismo() {
        // Arrange
        Long id = 3L;

        // Act
        impacto.setId(id);

        // Assert
        assertEquals(id, impacto.getId());
    }

    @Test
    @DisplayName("El deportista se guarda y se obtiene correctamente")
    public void deportista_SetDeportista_GetDeportistaDevuelveElMismo() {
        // Act
        impacto.setDeportista("Maria Lopez");

        // Assert
        assertEquals("Maria Lopez", impacto.getDeportista());
    }

    @Test
    @DisplayName("La fuerza se guarda y se obtiene correctamente")
    public void fuerza_SetFuerza_GetFuerzaDevuelveLaMisma() {
        // Act
        impacto.setFuerza(1200.75);

        // Assert
        assertEquals(1200.75, impacto.getFuerza());
    }

    @Test
    @DisplayName("La zona del cuerpo se guarda y se obtiene correctamente")
    public void zonaCuerpo_SetZonaCuerpo_GetZonaCuerpoDevuelveLaMisma() {
        // Act
        impacto.setZonaCuerpo("rodilla");

        // Assert
        assertEquals("rodilla", impacto.getZonaCuerpo());
    }

    @Test
    @DisplayName("El instante se guarda y se obtiene correctamente")
    public void instante_SetInstante_GetInstanteDevuelveElMismo() {
        // Arrange
        LocalDateTime instante = LocalDateTime.of(2026, 12, 11, 18, 0);

        // Act
        impacto.setInstante(instante);

        // Assert
        assertEquals(instante, impacto.getInstante());
    }
}
