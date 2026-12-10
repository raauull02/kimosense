package kimosense.demo.controller;

import kimosense.demo.service.AlertaService;
import kimosense.demo.service.ImpactoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Pagina de inicio del prototipo web de KimoSense.
 * Devuelve la vista "index" (templates/index.html).
 */
@Controller
public class InicioViewController {

    private final ImpactoService impactoService;
    private final AlertaService alertaService;

    public InicioViewController(ImpactoService impactoService, AlertaService alertaService) {
        this.impactoService = impactoService;
        this.alertaService = alertaService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("totalImpactos", impactoService.listar(null).size());
        model.addAttribute("alertasSinLeer", alertaService.listar(false).size());
        return "index";
    }
}
