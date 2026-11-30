package br.com.webplanet.controle;

import br.com.webplanet.utils.StatusUtils;
import br.com.webplanet.daos.Clientes;
import br.com.webplanet.daos.Usuario;
import br.com.webplanet.modelo.ClientesModelo;
import br.com.webplanet.modelo.UsuarioModelo;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class UsuarioControle {

    @GetMapping("/menuUsuario")
    public String menuUsuario() {
        return "menuUsuario";
    }

    @ModelAttribute("usuario")
    public Usuario criarUsuarioModelo() {
        Usuario u = new Usuario();
        u.setUsuCliente(new Clientes());
        return u;
    }

    @ModelAttribute("webConsultarClientes")
    public Map<Integer, String> consultarClientesMap() {
        Map<Integer, String> map = new HashMap<>();
        ClientesModelo cliM = new ClientesModelo();
        ArrayList<Clientes> lista = cliM.consultarClientes();
        for (Clientes c : lista) {
            map.put(c.getCliCodigo(), c.getCliNome());
        }
        return map;
    }

    @ModelAttribute("webConsultarUsuarios")
    public Map<Integer, String> consultarUsuariosMap() {
        Map<Integer, String> map = new HashMap<>();
        UsuarioModelo usuM = new UsuarioModelo();
        ArrayList<Usuario> lista = usuM.consultarUsuarios();
        for (Usuario u : lista) {
            map.put(u.getUsuCodigo(), "Usuário " + u.getUsuCodigo() + " - " + u.getUsuLogin());
        }
        return map;
    }

    @RequestMapping(value = "/listarTodosUsuario", method = RequestMethod.GET)
    public ModelAndView listarTodosUsuario(@RequestParam(value = "status", required = false) String status) {
        UsuarioModelo m = new UsuarioModelo();
        ModelAndView mv = new ModelAndView("listarTodosUsuario");
        StatusUtils.aplicar(mv, "usuarios", status, m::consultarUsuarios, m::consultarUsuariosInativos, Usuario::getUsuCodigo);
        return mv;
    }

    @RequestMapping(value = "/adicionarUsuario", method = RequestMethod.GET)
    public String adicionarUsuario() {
        return "adicionarUsuario";
    }

    @RequestMapping(value = "/adicionarUsuario", method = RequestMethod.POST)
    public String adicionarUsuario(@ModelAttribute("usuario") Usuario u, BindingResult bindingResult, Model modelo) {
        if (bindingResult.hasErrors()) {
            return "adicionarUsuario";
        }

        if (u.getUsuLogin() != null && !u.getUsuLogin().trim().isEmpty()
                && u.getUsuSenha() != null && !u.getUsuSenha().trim().isEmpty()
                && u.getUsuEmail() != null && !u.getUsuEmail().trim().isEmpty()
                && u.getUsuCliente() != null && u.getUsuCliente().getCliCodigo() > 0) {

            u.setStatus(1);
            UsuarioModelo usuM = new UsuarioModelo();
            usuM.inserirUsuario(u);
            modelo.addAttribute("mensagem", "Usuário cadastrado com sucesso");
        } else {
            modelo.addAttribute("mensagem", "Erro ao cadastrar usuário");
        }
        return "adicionarUsuario";
    }

    @RequestMapping(value = "/consultarUsuario", method = RequestMethod.GET)
    public String consultarUsuario() {
        return "consultarUsuario";
    }

    @RequestMapping(value = "/consultarUsuario", method = RequestMethod.POST)
    public String consultarUsuario(@ModelAttribute("usuario") Usuario u, BindingResult bindingResult, Model modelo) {
        if (bindingResult.hasErrors()) {
            return "consultarUsuario";
        }

        UsuarioModelo usuM = new UsuarioModelo();
        Usuario encontrado = usuM.consultarUsuarioCodigo(u.getUsuCodigo());

        if (encontrado != null) {
            modelo.addAttribute("UsuarioLogin", encontrado.getUsuLogin());
            modelo.addAttribute("UsuarioEmail", encontrado.getUsuEmail());
            modelo.addAttribute("UsuarioCliente", encontrado.getUsuCliente() != null ? encontrado.getUsuCliente().getCliCodigo() : "");
        } else {
            modelo.addAttribute("mensagem", "Usuário não encontrado");
        }
        return "consultarUsuario";
    }

    @RequestMapping(value = "/alterarUsuario", method = RequestMethod.GET)
    public String alterarUsuario(Model modelo) {
        modelo.addAttribute("webConsultarUsuarios", paraAlterarUsuario());
        return "alterarUsuario";
    }

    @RequestMapping(value = "/alterarUsuario", method = RequestMethod.POST)
public String alterarUsuario(@ModelAttribute("usuario") Usuario u,
                             BindingResult bindingResult,
                             Model modelo) {
        modelo.addAttribute("webConsultarUsuarios", paraAlterarUsuario());

    UsuarioModelo usuM = new UsuarioModelo();

    Usuario usuarioSelecionado = usuM.consultarUsuarioCodigo(u.getUsuCodigo());

    // Se acabou de selecionar um usuário, carrega os dados dele na tela
    if (usuarioSelecionado != null &&
        (u.getUsuLogin() == null || u.getUsuLogin().trim().isEmpty())) {

        modelo.addAttribute("usuario", usuarioSelecionado);
        return "alterarUsuario";
    }

    if (bindingResult.hasErrors()) {
        modelo.addAttribute("usuario", u);
        return "alterarUsuario";
    }

    if (u.getUsuLogin() != null && !u.getUsuLogin().trim().isEmpty()
            && u.getUsuEmail() != null && !u.getUsuEmail().trim().isEmpty()
            && u.getUsuCliente() != null
            && u.getUsuCliente().getCliCodigo() > 0) {

        // Se não digitou uma nova senha, mantém a atual
        if (u.getUsuSenha() == null || u.getUsuSenha().trim().isEmpty()) {
            if (usuarioSelecionado != null) {
                u.setUsuSenha(usuarioSelecionado.getUsuSenha());
            }
        }

        u.setStatus(1);
        usuM.alterarUsuario(u);

        Usuario vazio = new Usuario();
        vazio.setUsuCliente(new Clientes());

        modelo.addAttribute("usuario", vazio);
        modelo.addAttribute("mensagem", "Usuário alterado com sucesso!");

    } else {
        modelo.addAttribute("usuario",
                usuarioSelecionado != null ? usuarioSelecionado : u);
    }

    return "alterarUsuario";
}

    @RequestMapping(value = "/removerUsuario", method = RequestMethod.GET)
    public String removerUsuario() {
        return "removerUsuario";
    }

    @org.springframework.web.bind.annotation.PostMapping("/removerUsuario")
    public String processarRemocao(@ModelAttribute("usuario") Usuario entidade, BindingResult bindingResult,
            org.springframework.ui.Model modelo,
            @org.springframework.web.bind.annotation.RequestParam(value = "acao", required = false) String acao) {
        int cod = entidade.getUsuCodigo();

        if ("remover".equals(acao) && cod > 0) {
            // botão Remover: desativa (status = 0) e os triggers fazem a cascata
            String resultado = new br.com.webplanet.modelo.UsuarioModelo().deletarUsuario(cod);
            br.com.webplanet.utils.RemocaoUtils.preencher(modelo, resultado, "Usuário", cod);
            entidade.setUsuCodigo(0);                              // limpa a seleção
            modelo.addAttribute("webConsultarUsuarios", consultarUsuariosMap());   // atualiza o select
        } else if (cod > 0) {
            // onchange do select: só mostra os dados do registro escolhido
            try {
                consultarUsuario(entidade, bindingResult, modelo);
                if (!modelo.containsAttribute("mensagem")) {
                    modelo.addAttribute("selecionado", true);
                }
            } catch (Exception ex) {
                modelo.addAttribute("erro", "Usuário não encontrado.");
            }
        }
        return "removerUsuario";
    }

    /**
     * Botão "Apagar todos os usuários". O banco bloqueia DELETE (trigger), então
     * o padrão do sistema é desativar: todos os usuários ativos recebem status = 0
     * e podem ser reativados um a um em Alterar Usuário.
     * Exige digitar APAGAR para confirmar (além do confirm() do navegador).
     */
    @org.springframework.web.bind.annotation.PostMapping("/removerTodosUsuarios")
    public String removerTodosUsuarios(
            @RequestParam(value = "confirmacao", required = false) String confirmacao,
            Model modelo) {
        if (confirmacao == null || !"APAGAR".equalsIgnoreCase(confirmacao.trim())) {
            modelo.addAttribute("erro", "Confirmação inválida. Digite APAGAR para desativar todos os usuários.");
        } else {
            int total = new UsuarioModelo().desativarTodosUsuarios();
            if (total < 0) {
                modelo.addAttribute("erro", "Não foi possível desativar os usuários. Veja o log do servidor.");
            } else if (total == 0) {
                modelo.addAttribute("erro", "Não há usuários ativos para desativar.");
            } else {
                modelo.addAttribute("aviso", total + (total == 1 ? " usuário foi desativado" : " usuários foram desativados")
                        + " (status = 0). Nada é deletado de verdade: para reativar, use Alterar Usuário.");
            }
        }
        modelo.addAttribute("webConsultarUsuarios", consultarUsuariosMap());   // atualiza o select
        return "removerUsuario";
    }

    /** Dropdown da tela de alterar: ativos + inativos (status 0), para poder reativar salvando. */
    private Map<Integer, String> paraAlterarUsuario() {
        UsuarioModelo m = new UsuarioModelo();
        return StatusUtils.mapaSelect(m::consultarUsuarios, m::consultarUsuariosInativos, Usuario::getUsuCodigo,
                x -> "Usuário " + x.getUsuCodigo() + " - " + x.getUsuLogin());
    }
}