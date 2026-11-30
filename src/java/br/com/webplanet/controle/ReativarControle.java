package br.com.webplanet.controle;

import br.com.webplanet.modelo.ReativacaoModelo;
import br.com.webplanet.utils.StatusUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Botão "Reativar" das listagens (aparece nas linhas inativas quando o filtro
 * é "Inativos" ou "Todos"). Volta para a mesma listagem, no mesmo filtro.
 */
@Controller
public class ReativarControle {

    @PostMapping("/reativar")
    public String reativar(@RequestParam("entidade") String entidade,
            @RequestParam("codigo") int codigo,
            @RequestParam(value = "status", required = false) String status,
            RedirectAttributes ra) {

        String pagina = ReativacaoModelo.paginaListagem(entidade);
        if (pagina == null) {
            return "redirect:/";
        }

        String nome = ReativacaoModelo.nome(entidade);
        String r = new ReativacaoModelo().reativar(entidade, codigo);

        if ("reativado".equals(r)) {
            ra.addFlashAttribute("avisoReativar", nome + " nº " + codigo + " foi reativado e voltou para a lista de ativos.");
        } else if ("inexistente".equals(r)) {
            ra.addFlashAttribute("erroReativar", nome + " nº " + codigo + " não foi encontrado ou já está ativo.");
        } else if (r.startsWith("pai:")) {
            String pai = r.substring(4);
            ra.addFlashAttribute("erroReativar", "Não foi possível reativar " + nome + " nº " + codigo
                    + ": o registro de " + pai + " ligado a ele está inativo. Reative " + pai + " primeiro.");
        } else {
            ra.addFlashAttribute("erroReativar", "Não foi possível reativar " + nome + " nº " + codigo
                    + " (erro " + r + ").");
        }
        return "redirect:" + pagina + "?status=" + StatusUtils.normalizar(status);
    }
}