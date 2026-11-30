/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.webplanet.controle;

import br.com.webplanet.utils.StatusUtils;
import org.springframework.web.bind.annotation.RequestParam;
import br.com.webplanet.daos.Cidade;
import br.com.webplanet.modelo.CidadeModelo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

/**
 *
 * @author aluno
 */
@Controller
public class CidadeControle {

    @RequestMapping(value = "/menuCidade", method = RequestMethod.GET)
    public String menuCidade() {
        return "menuCidade";
    }

    @RequestMapping(value = "/DeletarCidade", method = RequestMethod.GET)
    public String deletarCidade() {
        return "removerCidade";
    }

    @RequestMapping(value = "/adicionarCidade", method = RequestMethod.GET)
    public ModelAndView adicionarCidade() {
        return new ModelAndView("adicionarCidade", "cidade", new Cidade());
    }

    @RequestMapping(value = "/ConsultarCidade", method = RequestMethod.GET)
    public ModelAndView consultarCidade() {
        return new ModelAndView("ConsultarCidade", "cidade", new Cidade());
    }

    @RequestMapping(value = "/alterarCidade", method = RequestMethod.GET)
    public ModelAndView alterarCidade() {
        ModelAndView mv = new ModelAndView("alterarCidade", "cidade", new Cidade());
        mv.addObject("webConsultarCidades", paraAlterarCidade());
        return mv;
    }

    @RequestMapping(value = "/listarTodasC", method = RequestMethod.GET)
    public ModelAndView listarTodasC(@RequestParam(value = "status", required = false) String status) {
        CidadeModelo m = new CidadeModelo();
        ModelAndView mv = new ModelAndView("listarTodasC");
        StatusUtils.aplicar(mv, "cidades", status, m::consultarCidades, m::consultarCidadesInativas, Cidade::getCodCidade);
        return mv;
    }

    @ModelAttribute("cidade")
    public Cidade criarCidadeModelo() {
        return new Cidade();
    }

    @ModelAttribute("webConsultarCidades")
    public Map<Integer, String> consultarCidades() {
        Map<Integer, String> map = new HashMap<>();
        CidadeModelo CidM = new CidadeModelo();
        ArrayList<Cidade> listaC = CidM.consultarCidades();

        for (int i = 0; i < listaC.size(); i++) {
            map.put(listaC.get(i).getCodCidade(), listaC.get(i).getNomeCidade());
        }
        return map;

    }

    @RequestMapping(value = "/adicionarCidade", method = RequestMethod.POST)
    public String adicionarCidade(@ModelAttribute("cidade") Cidade est, BindingResult bindingResult, Model modelo) {
        if (bindingResult.hasErrors()) {
            return "adicionarCidade";
        }
        CidadeModelo cidM = new CidadeModelo();
        
        if (est.getNomeCidade() != null && !est.getNomeCidade().trim().isEmpty()
                && est.getDdd() != null && !est.getDdd().trim().isEmpty()
                && est.getEstado() != null && !est.getEstado().trim().isEmpty()) {
            cidM.inserirCidade(est);
            modelo.addAttribute("mensagem", "Cidade cadastrada com sucesso");
        }
        else{
            modelo.addAttribute("mensagem", "Erro ao cadastrar cidade");
        }
        return "adicionarCidade";
    }

    /**
     *
     * @param est
     * @param bindingResult
     * @param modelo
     * @return
     */
    @RequestMapping(value = "/ConsultarCidade", method = RequestMethod.POST)
    public String ConsultarCidade(@ModelAttribute("cidade") Cidade est, BindingResult bindingResult, Model modelo) {
        if (bindingResult.hasErrors()) {
            return "ConsultarCidade";
        }
        CidadeModelo cidM = new CidadeModelo();
        Cidade cid = cidM.consultarCidadeCodigo(est.getCodCidade());
        modelo.addAttribute("CidadeNome", cid.getNomeCidade());
        modelo.addAttribute("CidadeDDD", cid.getDdd());
        modelo.addAttribute("CidadeEstado", cid.getEstado());
        return "ConsultarCidade";
    }

    /**
     * Trabalhando(pqp que saco isso, ter que estudar mais pra mexer nisso)*
     */
    @RequestMapping(value = "/alterarCidade", method = RequestMethod.POST)
    public String alterarCidade(@ModelAttribute("cidade") Cidade est, BindingResult bindingResult, Model modelo) {
        modelo.addAttribute("webConsultarCidades", paraAlterarCidade());
        if (bindingResult.hasErrors()) {
            return "alterarCidade";
        }

        CidadeModelo cidM = new CidadeModelo();
        Cidade cidadeSelect = cidM.consultarCidadeCodigo(est.getCodCidade());

        if (est.getNomeCidade() != null && !est.getNomeCidade().trim().isEmpty()
                && est.getDdd() != null && !est.getDdd().trim().isEmpty()
                && est.getEstado() != null && !est.getEstado().trim().isEmpty()) {

            cidM.alterarCidade(est);

            modelo.addAttribute("cidade", new Cidade());
            modelo.addAttribute("mensagem", "Cidade alterada com sucesso!");
        } else {
            modelo.addAttribute("cidade", cidadeSelect);
        }

        return "alterarCidade";
    }

    @org.springframework.web.bind.annotation.PostMapping("/DeletarCidade")
    public String processarRemocao(@ModelAttribute("cidade") Cidade entidade, BindingResult bindingResult,
            org.springframework.ui.Model modelo,
            @org.springframework.web.bind.annotation.RequestParam(value = "acao", required = false) String acao) {
        int cod = entidade.getCodCidade();

        if ("remover".equals(acao) && cod > 0) {
            // botão Remover: desativa (status = 0) e os triggers fazem a cascata
            String resultado = new br.com.webplanet.modelo.CidadeModelo().removerCidade(cod);
            br.com.webplanet.utils.RemocaoUtils.preencher(modelo, resultado, "Cidade", cod);
            entidade.setCodCidade(0);                              // limpa a seleção
            modelo.addAttribute("webConsultarCidades", consultarCidades());   // atualiza o select
        } else if (cod > 0) {
            // onchange do select: só mostra os dados do registro escolhido
            try {
                ConsultarCidade(entidade, bindingResult, modelo);
                if (!modelo.containsAttribute("mensagem")) {
                    modelo.addAttribute("selecionado", true);
                }
            } catch (Exception ex) {
                modelo.addAttribute("erro", "Cidade não encontrado.");
            }
        }
        return "removerCidade";
    }

    /** Dropdown da tela de alterar: ativos + inativos (status 0), para poder reativar salvando. */
    private Map<Integer, String> paraAlterarCidade() {
        CidadeModelo m = new CidadeModelo();
        return StatusUtils.mapaSelect(m::consultarCidades, m::consultarCidadesInativas, Cidade::getCodCidade,
                x -> x.getNomeCidade());
    }
}