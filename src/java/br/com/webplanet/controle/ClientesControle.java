/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.webplanet.controle;

import br.com.webplanet.utils.StatusUtils;
import org.springframework.web.bind.annotation.RequestParam;
import br.com.webplanet.daos.Clientes;
import br.com.webplanet.modelo.ClientesModelo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

/**
 *
 * @author aluno
 */
@Controller
public class ClientesControle {

    @GetMapping("/menuCliente")
    public String menuCliente() {
        return "menuCliente";
    }

    @ModelAttribute("cliente")
    public Clientes criarClienteModelo() {
        return new Clientes();
    }

    @ModelAttribute("webConsultaClientes")
    public Map<Integer, String> consultarClientes() {
        Map<Integer, String> fds = new HashMap<>();
        ClientesModelo con = new ClientesModelo();
        ArrayList<Clientes> lista = con.consultarClientes();

        for (int i = 0; i < lista.size(); i++) {
            fds.put(lista.get(i).getCliCodigo(), lista.get(i).getCliNome());
        }
        return fds;
    }

    @RequestMapping(value = "/listarTodos", method = RequestMethod.GET)
    public ModelAndView listarTodos(@RequestParam(value = "status", required = false) String status) {
        ClientesModelo m = new ClientesModelo();
        ModelAndView mv = new ModelAndView("listarTodos");
        StatusUtils.aplicar(mv, "clientes", status, m::consultarClientes, m::consultarClientesInativos, Clientes::getCliCodigo);
        return mv;
    }

    @RequestMapping(value = "/adicionarCliente", method = RequestMethod.GET)
    public ModelAndView adicionarCliente() {
        return new ModelAndView("adicionarCliente", "cliente", new Clientes());
    }

    @RequestMapping(value = "/adicionarCliente", method = RequestMethod.POST)
    public String adicionarCliente(@ModelAttribute("cliente") Clientes est, BindingResult bindingResult, Model modelo) {
        if (bindingResult.hasErrors()) {
            return "adicionarCliente";
        }

        if (est.getCliNome() != null && !est.getCliNome().trim().isEmpty()
                && est.getCliCPF() != null && !est.getCliCPF().trim().isEmpty()
                && (est.getCliSexo() == 'M' || est.getCliSexo() == 'F')) {

            est.setStatus(1);
            ClientesModelo cm = new ClientesModelo();
            cm.inserirCliente(est);
            modelo.addAttribute("mensagem", "Cliente cadastrado com sucesso");
        } else {
            modelo.addAttribute("mensagem", "Erro ao cadastrar cliente. Verifique nome, CPF e sexo.");
        }

        return "adicionarCliente";
    }

    @RequestMapping(value = "/consultarCliente", method = RequestMethod.GET)
    public ModelAndView consultarCliente() {
        return new ModelAndView("consultarCliente", "cliente", new Clientes());
    }

    @RequestMapping(value = "/consultarCliente", method = RequestMethod.POST)
    public String consultarCliente(@ModelAttribute("cliente") Clientes est, BindingResult bindingResult, Model modelo) {
        if (bindingResult.hasErrors()) {
            return "consultarCliente";
        }
        ClientesModelo con = new ClientesModelo();
        Clientes cli = con.consultarClienteCodigo(est.getCliCodigo());

        if (cli != null) {
            modelo.addAttribute("cliNome", cli.getCliNome());
            modelo.addAttribute("cliEndereco", cli.getCliEndereco());
            modelo.addAttribute("cliCPF", cli.getCliCPF());
            modelo.addAttribute("cliTelefone", cli.getCliTelefone());
            modelo.addAttribute("cliDataNasc", cli.getCliDataNasc());
            modelo.addAttribute("cliSexo",
                    cli.getCliSexo() == 'M' ? "Masculino"
                    : cli.getCliSexo() == 'F' ? "Feminino"
                    : "Não informado");
        } else {
            modelo.addAttribute("mensagem", "Cliente não encontrado");
        }

        return "consultarCliente";
    }

    @RequestMapping(value = "/alterarCliente", method = RequestMethod.GET)
    public ModelAndView alterarCliente() {
        ModelAndView mv = new ModelAndView("alterarCliente", "cliente", new Clientes());
        mv.addObject("webConsultaClientes", paraAlterarClientes());
        return mv;
    }

    @RequestMapping(value = "/alterarCliente", method = RequestMethod.POST)
    public String alterarCliente(@ModelAttribute("cliente") Clientes est, BindingResult bindingResult, Model modelo) {
        modelo.addAttribute("webConsultaClientes", paraAlterarClientes());
        if (bindingResult.hasErrors()) {
            return "alterarCliente";
        }

        ClientesModelo cliM = new ClientesModelo();
        Clientes clienteSelecionado = cliM.consultarClienteCodigo(est.getCliCodigo());

        if (est.getCliNome() != null && !est.getCliNome().trim().isEmpty()
                && est.getCliCPF() != null && !est.getCliCPF().trim().isEmpty()
                && (est.getCliSexo() == 'M' || est.getCliSexo() == 'F')) {

            est.setStatus(1);
            cliM.alterarCliente(est);

            modelo.addAttribute("cliente", new Clientes());
            modelo.addAttribute("mensagem", "Cliente alterado com sucesso!");
        } else {
            modelo.addAttribute("cliente", clienteSelecionado != null ? clienteSelecionado : est);
        }

        return "alterarCliente";
    }
    @GetMapping("/removerCliente")
    public String removerCliente() {
        return "removerCliente";
    }

    @org.springframework.web.bind.annotation.PostMapping("/removerCliente")
    public String processarRemocao(@ModelAttribute("cliente") Clientes entidade, BindingResult bindingResult,
            org.springframework.ui.Model modelo,
            @org.springframework.web.bind.annotation.RequestParam(value = "acao", required = false) String acao) {
        int cod = entidade.getCliCodigo();

        if ("remover".equals(acao) && cod > 0) {
            // botão Remover: desativa (status = 0) e os triggers fazem a cascata
            String resultado = new br.com.webplanet.modelo.ClientesModelo().deletarCliente(cod);
            br.com.webplanet.utils.RemocaoUtils.preencher(modelo, resultado, "Cliente", cod);
            entidade.setCliCodigo(0);                              // limpa a seleção
            modelo.addAttribute("webConsultaClientes", consultarClientes());   // atualiza o select
        } else if (cod > 0) {
            // onchange do select: só mostra os dados do registro escolhido
            try {
                consultarCliente(entidade, bindingResult, modelo);
                if (!modelo.containsAttribute("mensagem")) {
                    modelo.addAttribute("selecionado", true);
                }
            } catch (Exception ex) {
                modelo.addAttribute("erro", "Cliente não encontrado.");
            }
        }
        return "removerCliente";
    }

    /** Dropdown da tela de alterar: ativos + inativos (status 0), para poder reativar salvando. */
    private Map<Integer, String> paraAlterarClientes() {
        ClientesModelo m = new ClientesModelo();
        return StatusUtils.mapaSelect(m::consultarClientes, m::consultarClientesInativos, Clientes::getCliCodigo,
                x -> x.getCliNome());
    }
}