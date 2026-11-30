<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="includes/taglibs.jspf"%>
<!DOCTYPE html>
<html>
<head>
<%@ include file="includes/head.jspf"%>
</head>

<body>
	<%@ include file="includes/header.jspf"%>


	<div class="container">
		<%@ include file="includes/searchForm.jspf"%>

		<c:if test="${not empty searchError}">
			<div class="alert alert-error">
				<c:choose>
					<c:when test="${not empty searchErrorField}">
						<spring:message code="${searchErrorField}" var="searchErrorFieldLabel" />
						<spring:message code="search.invalid.field" arguments="${searchErrorFieldLabel}" htmlEscape="true" />
					</c:when>
					<c:otherwise>
						<spring:message code="${searchError}" />
					</c:otherwise>
				</c:choose>
				<c:if test="${not empty searchErrorDetail}">
					<br /><spring:escapeBody>${searchErrorDetail}</spring:escapeBody>
				</c:if>
			</div>
		</c:if>

		<c:if test="${result.totalAmount > 0}">
			<p>
				<spring:message code="label.showing.relation" />
				${result.displayAmount}/${result.totalAmount}.
				<spring:message code="label.click.to.analyse" />
			</p>
			<c:if test="${result.displayAmount < result.totalAmount}">
				<p>
					<spring:message code="warning.refine.search" />
				</p>
			</c:if>

			<table class="table table-striped">
				<thead>
					<tr>
						<th><spring:message code="label.id" /></th>
						<th><spring:message code="label.name" /></th>
						<th><spring:message code="label.type" /></th>
						<th><spring:message code="label.route" /></th>
						<th><spring:message code="label.ref" /></th>
						<th><spring:message code="label.network" /></th>
						<th><spring:message code="label.operator" /></th>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${result.relations}" var="relation" varStatus="status">
						<tr class="<c:if test="${status.index % 2 == 0}">odd</c:if>">
							<td><a href="analyzeRelation?relationId=${relation.relationId}"><spring:escapeBody>${relation.relationId}</spring:escapeBody></a></td>
							<td><a href="analyzeRelation?relationId=${relation.relationId}"><spring:escapeBody>${relation.name}</spring:escapeBody></a></td>
							<td><spring:escapeBody>${relation.relationType}</spring:escapeBody></td>
							<td><spring:escapeBody>${relation.route}</spring:escapeBody></td>
							<td><spring:escapeBody>${relation.ref}</spring:escapeBody></td>
							<td><spring:escapeBody>${relation.network}</spring:escapeBody></td>
							<td><spring:escapeBody>${relation.operator}</spring:escapeBody></td>
						</tr>
					</c:forEach>
				</tbody>
			</table>

		</c:if>
		<%@ include file="includes/footer.jspf"%>
	</div>
	<!-- /container -->
	<%@ include file="includes/javascript.jspf"%>
</body>
</html>




