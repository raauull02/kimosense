package kimosense.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "alerta")
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String tipo;
    private String mensaje;
    private double umbralSuperado;
    private LocalDateTime fechaEmision;
    private boolean leida;

    // Id del impacto que origino la alerta (opcional).
    private Long impactoId;

    public Alerta() {
    }

    public Alerta(String tipo, String mensaje, double umbralSuperado, Long impactoId) {
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.umbralSuperado = umbralSuperado;
        this.impactoId = impactoId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public double getUmbralSuperado() { return umbralSuperado; }
    public void setUmbralSuperado(double umbralSuperado) { this.umbralSuperado = umbralSuperado; }

    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDateTime fechaEmision) { this.fechaEmision = fechaEmision; }

    public boolean isLeida() { return leida; }
    public void setLeida(boolean leida) { this.leida = leida; }

    public Long getImpactoId() { return impactoId; }
    public void setImpactoId(Long impactoId) { this.impactoId = impactoId; }
}