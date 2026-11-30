package kimosense.demo.controller;

import java.util.List;
import kimosense.demo.model.Alerta;
import kimosense.demo.service.AlertaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/alertas")
public class AlertaController {

    private final AlertaService service;

    public AlertaController(AlertaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Alerta> listar(@RequestParam(value = "leida", required = false) Boolean leida) {
        return service.listar(leida);
    }

    @GetMapping("/{id}")
    public Alerta buscar(@PathVariable("id") Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<Alerta> crear(@RequestBody Alerta alerta) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(alerta));
    }

    @PutMapping("/{id}")
    public Alerta actualizar(@PathVariable("id") Long id, @RequestBody Alerta alerta) {
        return service.actualizar(id, alerta);
    }

    @PatchMapping("/{id}/leida")
    public Alerta marcarLeida(@PathVariable("id") Long id) {
        return service.marcarLeida(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable("id") Long id) {
        service.borrar(id);
        return ResponseEntity.noContent().build();
    }
}