package kimosense.demo.controller;

import kimosense.demo.model.Impacto;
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
 * Vistas HTML (Thymeleaf) para visualizar y gestionar impactos.
 *
 * GET  /web/impactos                -> listImpacto.html   (lista, filtro ?zona=)
 * GET  /web/impactos/nuevo          -> addImpacto.html    (formulario vacio)
 * POST /web/impactos                -> crea y vuelve a la lista
 * GET  /web/impactos/{id}/editar    -> updateImpacto.html (formulario con datos)
 * POST /web/impactos/{id}/editar    -> actualiza y vuelve a la lista
 * POST /web/impactos/{id}/borrar    -> borra y vuelve a la lista
 */
@Controller
@RequestMapping("/web/impactos")
public class ImpactoViewController {

    private final ImpactoService service;

    public ImpactoViewController(ImpactoService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(@RequestParam(value = "zona", required = false) String zona, Model model) {
        model.addAttribute("impactos", service.listar(zona));
        model.addAttribute("zona", zona);
        return "listImpacto";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("impacto", new Impacto());
        return "addImpacto";
    }

    @PostMapping
    public String crear(@ModelAttribute("impacto") Impacto impacto, BindingResult binding,
                        Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            model.addAttribute("error", "Revisa los datos: la fuerza debe ser un numero.");
            return "addImpacto";
        }
        try {
            service.crear(impacto);
        } catch (ResponseStatusException e) {
            model.addAttribute("error", e.getReason());
            return "addImpacto";
        }
        redirect.addFlashAttribute("ok", "Impacto registrado correctamente.");
        return "redirect:/web/impactos";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable("id") Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("impacto", service.buscar(id));
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
            return "redirect:/web/impactos";
        }
        return "updateImpacto";
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable("id") Long id, @ModelAttribute("impacto") Impacto impacto,
                             BindingResult binding, Model model, RedirectAttributes redirect) {
        impacto.setId(id);
        if (binding.hasErrors()) {
            model.addAttribute("error", "Revisa los datos: la fuerza debe ser un numero.");
            return "updateImpacto";
        }
        try {
            service.actualizar(id, impacto);
        } catch (ResponseStatusException e) {
            model.addAttribute("error", e.getReason());
            return "updateImpacto";
        }
        redirect.addFlashAttribute("ok", "Impacto actualizado correctamente.");
        return "redirect:/web/impactos";
    }

    @PostMapping("/{id}/borrar")
    public String borrar(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            service.borrar(id);
            redirect.addFlashAttribute("ok", "Impacto eliminado correctamente.");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/web/impactos";
    }
}
