<%@ tag pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="rows" required="true" type="java.util.List" %>
<%@ attribute name="total" required="true" type="java.lang.Number" %>
<section class="la-panel ls-breakdown">
    <div class="la-panel-head"><div><h2><c:out value="${title}"/></h2><p>Doanh thu thuần và số lượng bán ròng</p></div></div>
    <c:choose>
        <c:when test="${empty rows}"><t:statistics-empty>Không có sản phẩm bán trong kỳ.</t:statistics-empty></c:when>
        <c:otherwise>
            <div class="ls-bar-list">
                <c:forEach var="row" items="${rows}">
                    <c:set var="share" value="${total gt 0 ? row.revenue * 100.0 / total : null}"/>
                    <div class="ls-bar-item">
                        <div class="ls-bar-label"><strong><c:out value="${row.label}"/></strong><strong><t:statistics-value value="${row.revenue}" kind="money"/></strong></div>
                        <div class="ls-bar-track" aria-hidden="true"><span style="width:${empty share ? 0 : share}%"></span></div>
                        <div class="ls-bar-caption"><span><t:statistics-value value="${row.count}"/> sản phẩm</span><span><t:statistics-value value="${share}" kind="percent"/> doanh thu</span></div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>
