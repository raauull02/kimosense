package kimosense.demo.repository;

import java.util.List;
import kimosense.demo.model.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {

    List<Alerta> findByLeida(boolean leida);
}