package kimosense.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import kimosense.demo.model.Alerta;
import kimosense.demo.repository.AlertaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
public class AlertaServiceTest {

    @Mock
    AlertaRepository repository;

    @InjectMocks
    private AlertaService service;

    // ---------- listar ----------

    @Test
    @DisplayName("Si no se indica el filtro se devuelven todas las alertas")
    public void listar_SinFiltro_DevuelveTodas() {
        // Arrange
        List<Alerta> todas = Arrays.asList(new Alerta(), new Alerta(), new Alerta());
        when(repository.findAll()).thenReturn(todas);

        // Act
        List<Alerta> result = service.listar(null);

        // Assert
        assertEquals(3, result.size());
        verify(repository).findAll();
        verify(repository, never()).findByLeida(false);
        verify(repository, never()).findByLeida(true);
    }

    @Test
    @DisplayName("Con el filtro leida=true se devuelven solo las alertas leidas")
    public void listar_FiltroLeidas_DevuelveLasLeidas() {
        // Arrange
        Alerta leida = new Alerta("FUERZA", "mensaje", 800, null);
        leida.setLeida(true);
        when(repository.findByLeida(true)).thenReturn(Arrays.asList(leida));

        // Act
        List<Alerta> result = service.listar(true);

        // Assert
        assertEquals(1, result.size());
        assertTrue(result.get(0).isLeida());
        verify(repository).findByLeida(true);
        verify(repository, never()).findAll();
    }

    @Test
    @DisplayName("Con el filtro leida=false se devuelven solo las alertas sin leer")
    public void listar_FiltroSinLeer_DevuelveLasNoLeidas() {
        // Arrange
        Alerta pendiente = new Alerta("FUERZA", "mensaje", 800, null);
        when(repository.findByLeida(false)).thenReturn(Arrays.asList(pendiente));

        // Act
        List<Alerta> result = service.listar(false);

        // Assert
        assertEquals(1, result.size());
        assertFalse(result.get(0).isLeida());
        verify(repository).findByLeida(false);
        verify(repository, never()).findAll();
    }

    // ---------- buscar ----------

    @Test
    @DisplayName("Buscar una alerta existente la devuelve")
    public void buscar_AlertaExistente_DevuelveLaAlerta() {
        // Arrange
        Alerta alerta = new Alerta("FUERZA", "mensaje", 800, null);
        when(repository.findById(1L)).thenReturn(Optional.of(alerta));

        // Act
        Alerta result = service.buscar(1L);

        // Assert
        assertSame(alerta, result);
        verify(repository).findById(1L);
    }

    @Test
    @DisplayName("Buscar una alerta que no existe lanza un 404")
    public void buscar_AlertaNoExistente_Lanza404() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.buscar(99L));

        // Assert
        assertEquals(404, ex.getStatusCode().value());
        verify(repository).findById(99L);
    }

    // ---------- crear ----------

    @Test
    @DisplayName("Crear una alerta valida le pone fecha de emision y la deja sin leer")
    public void crear_AlertaValida_PoneFechaYNoLeida() {
        // Arrange
        Alerta alerta = new Alerta("FUERZA", "Impacto de 900 N", 800, 1L);
        alerta.setLeida(true);
        when(repository.save(alerta)).thenReturn(alerta);

        // Act
        Alerta result = service.crear(alerta);

        // Assert
        assertNotNull(result.getFechaEmision());
        assertFalse(result.isLeida());
        verify(repository).save(alerta);
    }

    @Test
    @DisplayName("Crear una alerta ignora el id recibido para que la base de datos asigne uno nuevo")
    public void crear_AlertaConId_PoneElIdANull() {
        // Arrange
        Alerta alerta = new Alerta("FUERZA", "Impacto de 900 N", 800, null);
        alerta.setId(50L);
        when(repository.save(alerta)).thenReturn(alerta);

        // Act
        Alerta result = service.crear(alerta);

        // Assert
        assertNull(result.getId());
        verify(repository).save(alerta);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    @DisplayName("Crear una alerta sin tipo lanza un 400 y no guarda")
    public void crear_TipoVacioONulo_Lanza400(String tipo) {
        // Arrange
        Alerta alerta = new Alerta(tipo, "mensaje", 800, null);

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.crear(alerta));

        // Assert
        assertEquals(400, ex.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    @DisplayName("Crear una alerta sin mensaje lanza un 400 y no guarda")
    public void crear_MensajeVacioONulo_Lanza400(String mensaje) {
        // Arrange
        Alerta alerta = new Alerta("FUERZA", mensaje, 800, null);

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.crear(alerta));

        // Assert
        assertEquals(400, ex.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    // ---------- actualizar ----------

    @Test
    @DisplayName("Actualizar una alerta existente cambia todos sus datos")
    public void actualizar_AlertaExistente_ActualizaLosDatos() {
        // Arrange
        Alerta existente = new Alerta("FUERZA", "mensaje antiguo", 800, 1L);
        Alerta datos = new Alerta("FRECUENCIA", "mensaje nuevo", 600, 2L);
        datos.setLeida(true);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        // Act
        Alerta result = service.actualizar(1L, datos);

        // Assert
        assertEquals("FRECUENCIA", result.getTipo());
        assertEquals("mensaje nuevo", result.getMensaje());
        assertEquals(600, result.getUmbralSuperado());
        assertEquals(2L, result.getImpactoId());
        assertTrue(result.isLeida());
        verify(repository).findById(1L);
        verify(repository).save(existente);
    }

    @Test
    @DisplayName("Actualizar una alerta que no existe lanza un 404 y no guarda")
    public void actualizar_AlertaNoExistente_Lanza404() {
        // Arrange
        Alerta datos = new Alerta("FUERZA", "mensaje", 800, null);
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.actualizar(99L, datos));

        // Assert
        assertEquals(404, ex.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Actualizar una alerta con datos no validos lanza un 400 y no guarda")
    public void actualizar_DatosNoValidos_Lanza400() {
        // Arrange
        Alerta existente = new Alerta("FUERZA", "mensaje", 800, null);
        Alerta datos = new Alerta("FUERZA", "", 800, null);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.actualizar(1L, datos));

        // Assert
        assertEquals(400, ex.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    // ---------- marcarLeida ----------

    @Test
    @DisplayName("Marcar como leida una alerta existente la deja leida y la guarda")
    public void marcarLeida_AlertaExistente_QuedaLeida() {
        // Arrange
        Alerta alerta = new Alerta("FUERZA", "mensaje", 800, null);
        when(repository.findById(1L)).thenReturn(Optional.of(alerta));
        when(repository.save(alerta)).thenReturn(alerta);

        // Act
        Alerta result = service.marcarLeida(1L);

        // Assert
        assertTrue(result.isLeida());
        verify(repository).save(alerta);
    }

    @Test
    @DisplayName("Marcar como leida una alerta que no existe lanza un 404 y no guarda")
    public void marcarLeida_AlertaNoExistente_Lanza404() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.marcarLeida(99L));

        // Assert
        assertEquals(404, ex.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    // ---------- borrar ----------

    @Test
    @DisplayName("Borrar una alerta existente la elimina del repositorio")
    public void borrar_AlertaExistente_LlamaADeleteById() {
        // Arrange
        Alerta alerta = new Alerta("FUERZA", "mensaje", 800, null);
        when(repository.findById(1L)).thenReturn(Optional.of(alerta));

        // Act
        service.borrar(1L);

        // Assert
        verify(repository).findById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    @DisplayName("Borrar una alerta que no existe lanza un 404 y no borra nada")
    public void borrar_AlertaNoExistente_Lanza404() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.borrar(99L));

        // Assert
        assertEquals(404, ex.getStatusCode().value());
        verify(repository, never()).deleteById(any());
    }
}
