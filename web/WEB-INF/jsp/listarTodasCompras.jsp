<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Consulta de Compras</title>
<link rel="preconnect" href="https://fonts.googleapis.com"><link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Figtree:wght@400;500;600&family=Unbounded:wght@500;600&display=swap" rel="stylesheet">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/listarT.css">
<script src="${pageContext.request.contextPath}/resources/js/listarT.js" defer></script>
</head>
<body>
<fmt:setLocale value="pt_BR"/>
<div class="sky" aria-hidden="true">
  <div class="plane"><span class="trail"></span>
    <svg viewBox="0 0 52 24"><path d="M2 12 22 10 30 2h4l-4 9h14l4-3h2l-2 4 2 4h-2l-4-3H30l4 9h-4l-8-8z"/></svg>
  </div>
  <div class="cloud c-back"><svg preserveAspectRatio="none"><filter id="f1" x="0" y="0" width="100%" height="100%"><feTurbulence type="fractalNoise" baseFrequency=".006 .014" numOctaves="5" seed="4"/><feColorMatrix values="0 0 0 0 1  0 0 0 0 1  0 0 0 0 1  2.2 0 0 0 -.85"/></filter><rect width="100%" height="100%" filter="url(#f1)"/></svg></div>
  <div class="cloud c-mid"><svg preserveAspectRatio="none"><filter id="f2" x="0" y="0" width="100%" height="100%"><feTurbulence type="fractalNoise" baseFrequency=".009 .02" numOctaves="5" seed="11"/><feColorMatrix values="0 0 0 0 1  0 0 0 0 1  0 0 0 0 1  2.4 0 0 0 -.9"/></filter><rect width="100%" height="100%" filter="url(#f2)"/></svg></div>
  <div class="cloud c-front"><svg preserveAspectRatio="none"><filter id="f3" x="0" y="0" width="100%" height="100%"><feTurbulence type="fractalNoise" baseFrequency=".012 .03" numOctaves="4" seed="23"/><feColorMatrix values="0 0 0 0 1  0 0 0 0 1  0 0 0 0 1  2.6 0 0 0 -1"/></filter><rect width="100%" height="100%" filter="url(#f3)"/></svg></div>
</div>
<main class="panel wide">
  <a class="back" href="${pageContext.request.contextPath}/menuCompra"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M15 5l-7 7 7 7"/></svg>Voltar</a>
  <header class="head"><h1 class="h1">Lista de compras</h1><span class="count">${fn:length(compras)} ${fn:length(compras) == 1 ? 'compra' : 'compras'}</span></header>
  <%@ include file="fragmentos/filtroStatus.jspf" %>
  <div class="tbl-wrap">
  <table>
    <thead>
      <tr>
        <th>Código</th>
        <th>Forma de pagamento</th>
        <th>Valor</th>
        <th>Data</th>
        <th>Cliente</th>
        <th>Pacote</th>
      </tr>
    </thead>
    <tbody>
      <c:forEach var="compra" items="${compras}">
        <tr>
          <td><span class="chip">${compra.codCompra}</span><c:if test="${inativos[compra.codCompra]}"><span class="badge-inativo">inativo</span><form method="POST" action="${pageContext.request.contextPath}/reativar" class="form-reativar"><input type="hidden" name="entidade" value="compra"><input type="hidden" name="codigo" value="${compra.codCompra}"><input type="hidden" name="status" value="${filtroStatus}"><button type="submit" class="btn-reativar" title="Voltar este registro para ativo">Reativar</button></form></c:if></td>
          <td>${compra.formaPagamento}</td>
          <td class="num"><fmt:formatNumber value="${compra.valor}" type="currency"/></td>
          <td>${fn:substring(compra.dataCompra,8,10)}/${fn:substring(compra.dataCompra,5,7)}/${fn:substring(compra.dataCompra,0,4)}</td>
          <c:choose>
            <c:when test="${empty compra.codCliente}"><td class="suave">—</td></c:when>
            <c:otherwise><td>Cliente ${compra.codCliente.cliCodigo}</td></c:otherwise>
          </c:choose>
          <c:choose>
            <c:when test="${empty compra.codPacote}"><td class="suave">—</td></c:when>
            <c:otherwise><td>Pacote ${compra.codPacote.codPacote}</td></c:otherwise>
          </c:choose>
        </tr>
      </c:forEach>
      <c:if test="${empty compras}">
        <tr><td colspan="6" class="vazio-lista">Nenhuma compra encontrada.</td></tr>
      </c:if>
    </tbody>
  </table>
  </div>
</main>
</body>
</html>