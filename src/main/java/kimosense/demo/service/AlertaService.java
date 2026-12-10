package kimosense.demo.service;

import java.time.LocalDateTime;
import java.util.List;
import kimosense.demo.model.Alerta;
import kimosense.demo.repository.AlertaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AlertaService {

    private final AlertaRepository repository;

    public AlertaService(AlertaRepository repository) {
        this.repository = repository;
    }

    public List<Alerta> listar(Boolean leida) {
        if (leida == null) {
            return repository.findAll();
        }
        return repository.findByLeida(leida);
    }

    public Alerta buscar(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la alerta " + id));
    }

    public Alerta crear(Alerta alerta) {
        validar(alerta);
        alerta.setId(null);
        alerta.setFechaEmision(LocalDateTime.now());
        alerta.setLeida(false);
        return repository.save(alerta);
    }

    public Alerta actualizar(Long id, Alerta datos) {
        Alerta existente = buscar(id);
        validar(datos);
        existente.setTipo(datos.getTipo());
        existente.setMensaje(datos.getMensaje());
        existente.setUmbralSuperado(datos.getUmbralSuperado());
        existente.setImpactoId(datos.getImpactoId());
        existente.setLeida(datos.isLeida());
        return repository.save(existente);
    }

    // Marca la alerta como vista por el destinatario.
    public Alerta marcarLeida(Long id) {
        Alerta alerta = buscar(id);
        alerta.setLeida(true);
        return repository.save(alerta);
    }

    public void borrar(Long id) {
        buscar(id);
        repository.deleteById(id);
    }
    // Comprueba que la alerta tiene tipo y mensaje. Si falta alguno,
    // devuelve un 400 (solicitud incorrecta) con un mensaje explicativo.
    private void validar(Alerta alerta) {
        if (alerta.getTipo() == null || alerta.getTipo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tipo de alerta es obligatorio");
        }
        if (alerta.getMensaje() == null || alerta.getMensaje().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El mensaje es obligatorio");
        }
    }
}