package kimosense.demo.controller;

import kimosense.demo.model.Alerta;
import kimosense.demo.service.AlertaService;
import kimosense.demo.service.ImpactoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Vistas HTML (Thymeleaf) para notificar y gestionar alertas.
 *
 * GET  /web/alertas                 -> listAlerta.html   (lista, filtro ?leida=true|false)
 * GET  /web/alertas/nueva           -> addAlerta.html    (formulario vacio)
 * POST /web/alertas                 -> crea y vuelve a la lista
 * GET  /web/alertas/{id}/editar     -> updateAlerta.html (formulario con datos)
 * POST /web/alertas/{id}/editar     -> actualiza y vuelve a la lista
 * POST /web/alertas/{id}/leida      -> marca como leida
 * POST /web/alertas/{id}/borrar     -> borra y vuelve a la lista
 */
@Controller
@RequestMapping("/web/alertas")
public class AlertaViewController {

    private final AlertaService service;
    private final ImpactoService impactoService;

    public AlertaViewController(AlertaService service, ImpactoService impactoService) {
        this.service = service;
        this.impactoService = impactoService;
    }

    @GetMapping
    public String listar(@RequestParam(value = "leida", required = false) Boolean leida, Model model) {
        model.addAttribute("alertas", service.listar(leida));
        model.addAttribute("filtro", leida);
        return "listAlerta";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("alerta", new Alerta());
        model.addAttribute("impactos", impactoService.listar(null));
        return "addAlerta";
    }

    @PostMapping
    public String crear(@ModelAttribute("alerta") Alerta alerta, BindingResult binding,
                        Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            model.addAttribute("error", "Revisa los datos: el umbral debe ser un numero.");
            model.addAttribute("impactos", impactoService.listar(null));
            return "addAlerta";
        }
        try {
            service.crear(alerta);
        } catch (ResponseStatusException e) {
            model.addAttribute("error", e.getReason());
            model.addAttribute("impactos", impactoService.listar(null));
            return "addAlerta";
        }
        redirect.addFlashAttribute("ok", "Alerta creada correctamente.");
        return "redirect:/web/alertas";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable("id") Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("alerta", service.buscar(id));
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
            return "redirect:/web/alertas";
        }
        model.addAttribute("impactos", impactoService.listar(null));
        return "updateAlerta";
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable("id") Long id, @ModelAttribute("alerta") Alerta alerta,
                             BindingResult binding, Model model, RedirectAttributes redirect) {
        alerta.setId(id);
        if (binding.hasErrors()) {
            model.addAttribute("error", "Revisa los datos: el umbral debe ser un numero.");
            model.addAttribute("impactos", impactoService.listar(null));
            return "updateAlerta";
        }
        try {
            service.actualizar(id, alerta);
        } catch (ResponseStatusException e) {
            model.addAttribute("error", e.getReason());
            model.addAttribute("impactos", impactoService.listar(null));
            return "updateAlerta";
        }
        redirect.addFlashAttribute("ok", "Alerta actualizada correctamente.");
        return "redirect:/web/alertas";
    }

    @PostMapping("/{id}/leida")
    public String marcarLeida(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            service.marcarLeida(id);
            redirect.addFlashAttribute("ok", "Alerta marcada como leida.");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/web/alertas";
    }

    @PostMapping("/{id}/borrar")
    public String borrar(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            service.borrar(id);
            redirect.addFlashAttribute("ok", "Alerta eliminada correctamente.");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/web/alertas";
    }
}
