package br.com.webplanet.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import org.springframework.web.servlet.ModelAndView;

/**
 * Filtro por status (ativos / inativos / todos) das telas de listagem e
 * dropdowns das telas de alteração. Nada é apagado de verdade no sistema:
 * "inativo" = status 0, e salvar o registro na tela de alterar o reativa.
 */
public class StatusUtils {

    public static final String ATIVOS = "ativos";
    public static final String INATIVOS = "inativos";
    public static final String TODOS = "todos";

    
    public static String normalizar(String filtro) {
        if (INATIVOS.equals(filtro) || TODOS.equals(filtro)) {
            return filtro;
        }
        return ATIVOS;
    }

    public static <T> void aplicar(ModelAndView mv, String nomeLista, String status,
            Supplier<? extends List<T>> ativos, Supplier<? extends List<T>> inativos,
            ToIntFunction<T> codigo) {
        String filtro = normalizar(status);
        List<T> listaAtivos = INATIVOS.equals(filtro) ? new ArrayList<T>() : ativos.get();
        List<T> listaInativos = ATIVOS.equals(filtro) ? new ArrayList<T>() : inativos.get();

        ArrayList<T> resultado = new ArrayList<>(listaAtivos);
        resultado.addAll(listaInativos);
        if (TODOS.equals(filtro)) {
            Collections.sort(resultado, Comparator.comparingInt(codigo));
        }

        Map<Integer, Boolean> marcaInativos = new HashMap<>();
        for (T t : listaInativos) {
            marcaInativos.put(codigo.applyAsInt(t), Boolean.TRUE);
        }

        mv.addObject(nomeLista, resultado);
        mv.addObject("filtroStatus", filtro);
        mv.addObject("inativos", marcaInativos);
    }

    public static <T> Map<Integer, String> mapaSelect(Supplier<? extends List<T>> ativos,
            Supplier<? extends List<T>> inativos, ToIntFunction<T> codigo,
            Function<T, String> rotulo) {
        Map<Integer, String> map = new TreeMap<>();
        for (T t : ativos.get()) {
            map.put(codigo.applyAsInt(t), rotulo.apply(t));
        }
        for (T t : inativos.get()) {
            map.put(codigo.applyAsInt(t), rotulo.apply(t) + " (inativo)");
        }
        return map;
    }
}