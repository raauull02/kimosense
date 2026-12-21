package kimosense.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import kimosense.demo.model.Impacto;
import kimosense.demo.repository.ImpactoRepository;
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
public class ImpactoServiceTest {

    @Mock
    ImpactoRepository repository;

    @InjectMocks
    private ImpactoService service;

    // ---------- listar ----------

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Si la zona es nula o vacia se devuelven todos los impactos")
    public void listar_ZonaNulaOVacia_DevuelveTodos(String zona) {
        // Arrange
        List<Impacto> todos = Arrays.asList(new Impacto(), new Impacto());
        when(repository.findAll()).thenReturn(todos);

        // Act
        List<Impacto> result = service.listar(zona);

        // Assert
        assertEquals(2, result.size());
        verify(repository).findAll();
        verify(repository, never()).findByZonaCuerpoIgnoreCase(any());
    }

    @Test
    @DisplayName("Si se indica una zona se filtran los impactos por esa zona")
    public void listar_ConZona_DevuelveSoloLosDeEsaZona() {
        // Arrange
        Impacto hombro = new Impacto("Carlos", 500, "hombro", null);
        when(repository.findByZonaCuerpoIgnoreCase("hombro")).thenReturn(Arrays.asList(hombro));

        // Act
        List<Impacto> result = service.listar("hombro");

        // Assert
        assertEquals(1, result.size());
        assertSame(hombro, result.get(0));
        verify(repository).findByZonaCuerpoIgnoreCase("hombro");
        verify(repository, never()).findAll();
    }

    // ---------- buscar ----------

    @Test
    @DisplayName("Buscar un impacto existente lo devuelve")
    public void buscar_ImpactoExistente_DevuelveElImpacto() {
        // Arrange
        Impacto impacto = new Impacto("Carlos", 500, "hombro", null);
        when(repository.findById(1L)).thenReturn(Optional.of(impacto));

        // Act
        Impacto result = service.buscar(1L);

        // Assert
        assertSame(impacto, result);
        verify(repository).findById(1L);
    }

    @Test
    @DisplayName("Buscar un impacto que no existe lanza un 404")
    public void buscar_ImpactoNoExistente_Lanza404() {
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
    @DisplayName("Crear un impacto valido sin instante le pone la fecha actual y lo guarda")
    public void crear_ImpactoValidoSinInstante_PoneInstanteYGuarda() {
        // Arrange
        Impacto impacto = new Impacto("Carlos", 950, "hombro", null);
        when(repository.save(impacto)).thenReturn(impacto);

        // Act
        Impacto result = service.crear(impacto);

        // Assert
        assertNotNull(result.getInstante());
        verify(repository).save(impacto);
    }

    @Test
    @DisplayName("Crear un impacto con instante conserva el instante indicado")
    public void crear_ImpactoConInstante_ConservaElInstante() {
        // Arrange
        LocalDateTime instante = LocalDateTime.of(2026, 12, 1, 9, 0);
        Impacto impacto = new Impacto("Carlos", 950, "hombro", instante);
        when(repository.save(impacto)).thenReturn(impacto);

        // Act
        Impacto result = service.crear(impacto);

        // Assert
        assertEquals(instante, result.getInstante());
        verify(repository).save(impacto);
    }

    @Test
    @DisplayName("Crear un impacto ignora el id recibido para que la base de datos asigne uno nuevo")
    public void crear_ImpactoConId_PoneElIdANull() {
        // Arrange
        Impacto impacto = new Impacto("Carlos", 950, "hombro", null);
        impacto.setId(50L);
        when(repository.save(impacto)).thenReturn(impacto);

        // Act
        Impacto result = service.crear(impacto);

        // Assert
        assertNull(result.getId());
        verify(repository).save(impacto);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -5, -0.1})
    @DisplayName("Crear un impacto con fuerza menor o igual que 0 lanza un 400 y no guarda")
    public void crear_FuerzaNoPositiva_Lanza400(double fuerza) {
        // Arrange
        Impacto impacto = new Impacto("Carlos", fuerza, "hombro", null);

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.crear(impacto));

        // Assert
        assertEquals(400, ex.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    @DisplayName("Crear un impacto sin zona del cuerpo lanza un 400 y no guarda")
    public void crear_ZonaVaciaONula_Lanza400(String zona) {
        // Arrange
        Impacto impacto = new Impacto("Carlos", 500, zona, null);

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.crear(impacto));

        // Assert
        assertEquals(400, ex.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    // ---------- actualizar ----------

    @Test
    @DisplayName("Actualizar un impacto existente cambia sus datos y el instante indicado")
    public void actualizar_ImpactoExistenteConInstante_ActualizaTodo() {
        // Arrange
        Impacto existente = new Impacto("Carlos", 950, "hombro", LocalDateTime.of(2026, 1, 1, 0, 0));
        LocalDateTime nuevoInstante = LocalDateTime.of(2026, 12, 5, 12, 0);
        Impacto datos = new Impacto("Maria", 900, "rodilla", nuevoInstante);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        // Act
        Impacto result = service.actualizar(1L, datos);

        // Assert
        assertEquals("Maria", result.getDeportista());
        assertEquals(900, result.getFuerza());
        assertEquals("rodilla", result.getZonaCuerpo());
        assertEquals(nuevoInstante, result.getInstante());
        verify(repository).findById(1L);
        verify(repository).save(existente);
    }

    @Test
    @DisplayName("Actualizar un impacto sin instante nuevo mantiene el instante anterior")
    public void actualizar_ImpactoSinInstante_MantieneElInstanteAnterior() {
        // Arrange
        LocalDateTime instanteOriginal = LocalDateTime.of(2026, 1, 1, 0, 0);
        Impacto existente = new Impacto("Carlos", 950, "hombro", instanteOriginal);
        Impacto datos = new Impacto("Carlos", 900, "hombro", null);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        // Act
        Impacto result = service.actualizar(1L, datos);

        // Assert
        assertEquals(instanteOriginal, result.getInstante());
        assertEquals(900, result.getFuerza());
        verify(repository).save(existente);
    }

    @Test
    @DisplayName("Actualizar un impacto que no existe lanza un 404 y no guarda")
    public void actualizar_ImpactoNoExistente_Lanza404() {
        // Arrange
        Impacto datos = new Impacto("Carlos", 900, "hombro", null);
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.actualizar(99L, datos));

        // Assert
        assertEquals(404, ex.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Actualizar un impacto con fuerza no valida lanza un 400 y no guarda")
    public void actualizar_FuerzaNoValida_Lanza400() {
        // Arrange
        Impacto existente = new Impacto("Carlos", 950, "hombro", null);
        Impacto datos = new Impacto("Carlos", -5, "hombro", null);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.actualizar(1L, datos));

        // Assert
        assertEquals(400, ex.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    // ---------- borrar ----------

    @Test
    @DisplayName("Borrar un impacto existente lo elimina del repositorio")
    public void borrar_ImpactoExistente_LlamaADeleteById() {
        // Arrange
        Impacto impacto = new Impacto("Carlos", 950, "hombro", null);
        when(repository.findById(1L)).thenReturn(Optional.of(impacto));

        // Act
        service.borrar(1L);

        // Assert
        verify(repository).findById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    @DisplayName("Borrar un impacto que no existe lanza un 404 y no borra nada")
    public void borrar_ImpactoNoExistente_Lanza404() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.borrar(99L));

        // Assert
        assertEquals(404, ex.getStatusCode().value());
        verify(repository, never()).deleteById(any());
    }
}
