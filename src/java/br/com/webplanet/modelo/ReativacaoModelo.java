package br.com.webplanet.modelo;

import br.com.webplanet.conexao.ConexaoMySQLSky;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Reativa (status 0 -> 1) um registro de qualquer tabela do sistema, pelo botão
 * "Reativar" das listagens. Nomes de tabela/coluna vêm de uma lista fixa
 * (nunca do que o usuário envia), então não há SQL injection.
 *
 * Antes de reativar, confere se o "pai" do registro está ativo (ex.: hotel ->
 * cidade). Reativar um filho com o pai inativo deixaria o dado inconsistente.
 */
public class ReativacaoModelo {

    private static class Def {
        final String nome, tabela, pk, pagina;
        final String[][] pais; // {colunaFk, tabelaPai, pkPai, nomePai}

        Def(String nome, String tabela, String pk, String pagina, String[][] pais) {
            this.nome = nome;
            this.tabela = tabela;
            this.pk = pk;
            this.pagina = pagina;
            this.pais = pais;
        }
    }

    private static final String[][] SEM_PAIS = {};
    private static final Map<String, Def> DEFS = new HashMap<>();

    static {
        DEFS.put("aeroporto", new Def("Aeroporto", "aeroporto", "cod_aeroporto", "/listarTodasAero",
                new String[][]{{"cod_cidade", "cidade", "cod_cidade", "Cidade"}}));
        DEFS.put("assento", new Def("Assento", "assento", "cod_assento", "/listarTodosAssentos",
                new String[][]{{"cod_voo", "voo", "cod_voo", "Voo"},
                {"cod_destino", "aeroporto", "cod_aeroporto", "Aeroporto"},
                {"cod_local_partida", "aeroporto", "cod_aeroporto", "Aeroporto"}}));
        DEFS.put("cidade", new Def("Cidade", "cidade", "cod_cidade", "/listarTodasC", SEM_PAIS));
        DEFS.put("cliente", new Def("Cliente", "cliente", "cod_cliente", "/listarTodos", SEM_PAIS));
        DEFS.put("compra", new Def("Compra", "compra", "cod_compra", "/listarTodasCompras",
                new String[][]{{"cod_cliente", "cliente", "cod_cliente", "Cliente"},
                {"cod_pacote", "pacote", "cod_pacote", "Pacote"}}));
        DEFS.put("hotel", new Def("Hotel", "hotel", "cod_hotel", "/listarTodosHotel",
                new String[][]{{"cod_cidade", "cidade", "cod_cidade", "Cidade"}}));
        DEFS.put("pacote", new Def("Pacote", "pacote", "cod_pacote", "/listarTodasP",
                new String[][]{{"cod_assento", "assento", "cod_assento", "Assento"},
                {"cod_quarto", "quarto", "cod_quarto", "Quarto"}}));
        DEFS.put("ponto", new Def("Ponto turístico", "ponto_turistico", "cod_ponto", "/listarPontos",
                new String[][]{{"cod_cidade", "cidade", "cod_cidade", "Cidade"}}));
        DEFS.put("quarto", new Def("Quarto", "quarto", "cod_quarto", "/listarQuartos",
                new String[][]{{"cod_hotel", "hotel", "cod_hotel", "Hotel"}}));
        DEFS.put("usuario", new Def("Usuário", "usuario", "cod_usuario", "/listarTodosUsuario",
                new String[][]{{"cod_cliente", "cliente", "cod_cliente", "Cliente"}}));
        DEFS.put("voo", new Def("Voo", "voo", "cod_voo", "/listarVoos",
                new String[][]{{"cod_destino", "aeroporto", "cod_aeroporto", "Aeroporto"},
                {"cod_local_partida", "aeroporto", "cod_aeroporto", "Aeroporto"}}));
    }

    /** Página de listagem da entidade, ou null se a entidade não existe. */
    public static String paginaListagem(String entidade) {
        Def d = DEFS.get(entidade);
        return d == null ? null : d.pagina;
    }

    public static String nome(String entidade) {
        Def d = DEFS.get(entidade);
        return d == null ? entidade : d.nome;
    }

    /**
     * Retorna "reativado", "inexistente" (não achou ou já estava ativo),
     * "pai:NomeDoPai" (pai inativo, nada foi alterado), "entidade-invalida",
     * "sem-conexao" ou o SQLState em caso de erro.
     */
    public String reativar(String entidade, int codigo) {
        Def d = DEFS.get(entidade);
        if (d == null) {
            return "entidade-invalida";
        }
        Connection conn = new ConexaoMySQLSky().conectar();
        if (conn == null) {
            return "sem-conexao";
        }
        try {
            // 1) existe e está inativo?
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT status FROM " + d.tabela + " WHERE " + d.pk + " = ?")) {
                st.setInt(1, codigo);
                try (ResultSet rs = st.executeQuery()) {
                    if (!rs.next() || rs.getInt("status") != 0) {
                        return "inexistente";
                    }
                }
            }
            // 2) algum pai inativo?
            for (String[] pai : d.pais) {
                String sql = "SELECT 1 FROM " + d.tabela + " c JOIN " + pai[1] + " p ON p." + pai[2]
                        + " = c." + pai[0] + " WHERE c." + d.pk + " = ? AND p.status = 0 LIMIT 1";
                try (PreparedStatement st = conn.prepareStatement(sql)) {
                    st.setInt(1, codigo);
                    try (ResultSet rs = st.executeQuery()) {
                        if (rs.next()) {
                            return "pai:" + pai[3];
                        }
                    }
                }
            }
            // 3) reativa
            try (PreparedStatement st = conn.prepareStatement(
                    "UPDATE " + d.tabela + " SET status = 1 WHERE " + d.pk + " = ? AND status = 0")) {
                st.setInt(1, codigo);
                return st.executeUpdate() > 0 ? "reativado" : "inexistente";
            }
        } catch (SQLException ex) {
            System.out.println(ex);
            return ex.getSQLState() != null ? ex.getSQLState() : "erro";
        } finally {
            try {
                conn.close();
            } catch (SQLException ignore) {
            }
        }
    }
}