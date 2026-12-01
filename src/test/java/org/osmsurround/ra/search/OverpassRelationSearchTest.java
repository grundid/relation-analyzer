package org.osmsurround.ra.search;

import static org.junit.Assert.*;

import java.util.List;

import org.junit.Test;
import org.osmsurround.ra.TestBase;
import org.osmsurround.ra.dao.Relation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequest;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.social.test.client.MockRestServiceServer;
import org.springframework.social.test.client.RequestMatchers;
import org.springframework.social.test.client.ResponseCreator;
import org.springframework.social.test.client.ResponseCreators;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriTemplate;

public class OverpassRelationSearchTest extends TestBase {

	private static final String OVERPASS_URL = "https://overpass-api.de/api/interpreter?data={data}";

	@Autowired
	private OverpassRelationSearch overpassRelationSearch;
	@Autowired
	private RestTemplate restTemplate;

	private SearchModel createModel() {
		SearchModel searchModel = new SearchModel();
		searchModel.setName("rheinradweg");
		searchModel.setRoute("bicycle");
		return searchModel;
	}

	private void prepareResponse(SearchModel searchModel, ResponseCreator responseCreator) {
		MockRestServiceServer mockServer = MockRestServiceServer.createServer(restTemplate);
		mockServer.expect(
				RequestMatchers.requestTo(new UriTemplate(OVERPASS_URL).expand(
						new OverpassQuery(searchModel).getQuery()).toString()))
				.andExpect(RequestMatchers.method(HttpMethod.GET)).andRespond(responseCreator);
	}

	private HttpHeaders createHeaders(MediaType mediaType) {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(mediaType);
		return headers;
	}

	private RelationSearchException searchForException(SearchModel searchModel) {
		try {
			overpassRelationSearch.search(searchModel);
		}
		catch (RelationSearchException e) {
			return e;
		}
		fail("RelationSearchException expected");
		return null;
	}

	private RelationSearchException searchForStatus(HttpStatus status) {
		SearchModel searchModel = createModel();
		prepareResponse(searchModel, ResponseCreators.withResponse("", createHeaders(MediaType.TEXT_HTML), status,
				status.getReasonPhrase()));
		return searchForException(searchModel);
	}

	@Test
	public void testSearch() throws Exception {
		SearchModel searchModel = createModel();
		prepareResponse(searchModel, ResponseCreators.withResponse(new ClassPathResource(
				"/overpass/search-rheinradweg.xml", ClassLoader.getSystemClassLoader()),
				createHeaders(MediaType.APPLICATION_XML)));
		SearchResult result = overpassRelationSearch.search(searchModel);
		assertEquals(44, result.getTotalAmount());
		List<Relation> relations = result.getRelations();
		assertEquals(44, relations.size());
		for (int i = 1; i < relations.size(); i++)
			assertTrue(relations.get(i - 1).getName().compareToIgnoreCase(relations.get(i).getName()) <= 0);
		int superroutes = 0;
		for (Relation relation : relations) {
			assertEquals("bicycle", relation.getRoute());
			assertTrue(relation.getName().toLowerCase().contains("rheinradweg"));
			if ("superroute".equals(relation.getRelationType()))
				superroutes++;
			else
				assertEquals("route", relation.getRelationType());
			if (relation.getRelationId() == 2171555) {
				assertEquals("superroute", relation.getRelationType());
				assertEquals("EuroVelo 15 - Rheinradweg", relation.getName());
				assertEquals("EV15", relation.getRef());
				assertEquals("icn", relation.getNetwork());
				assertEquals("European Cyclists' Federation", relation.getOperator());
			}
		}
		assertEquals(2, superroutes);
	}

	@Test
	public void testSearchMoreThanDisplayed() throws Exception {
		SearchModel searchModel = new SearchModel();
		searchModel.setName("weg");
		prepareResponse(searchModel, ResponseCreators.withResponse(new ClassPathResource("/overpass/search-weg.xml",
				ClassLoader.getSystemClassLoader()), createHeaders(MediaType.APPLICATION_XML)));
		SearchResult result = overpassRelationSearch.search(searchModel);
		assertEquals(54815, result.getTotalAmount());
		assertEquals(100, result.getDisplayAmount());
		assertEquals(100, result.getRelations().size());
	}

	@Test
	public void testSearchNonAsciiWithoutCharset() throws Exception {
		SearchModel searchModel = new SearchModel();
		searchModel.setOperator("itc");
		prepareResponse(searchModel, ResponseCreators.withResponse(new ClassPathResource("/overpass/search-itc.xml",
				ClassLoader.getSystemClassLoader()), createHeaders(MediaType.valueOf("application/osm3s+xml"))));
		SearchResult result = overpassRelationSearch.search(searchModel);
		assertEquals(1884, result.getTotalAmount());
		String name = null;
		for (Relation relation : result.getRelations())
			if (relation.getRelationId() == 1281833)
				name = relation.getName();
		assertEquals("דרך דיפנבייקר", name);
	}

	@Test
	public void testInvalidPattern() throws Exception {
		SearchModel searchModel = new SearchModel();
		searchModel.setName("rhein");
		searchModel.setRoute("rhein(");
		prepareResponse(searchModel, ResponseCreators.withResponse(new ClassPathResource(
				"/overpass/error-invalid-route.html", ClassLoader.getSystemClassLoader()),
				createHeaders(MediaType.TEXT_HTML), HttpStatus.BAD_REQUEST, "Bad Request"));
		RelationSearchException e = searchForException(searchModel);
		assertEquals("search.invalid", e.getErrorCode());
		assertEquals(SearchField.ROUTE, e.getField());
		assertEquals("static error: Invalid regular expression: \"^(rhein()\"", e.getDetail());
	}

	@Test
	public void testInvalidPatternWithoutDetail() throws Exception {
		RelationSearchException e = searchForStatus(HttpStatus.BAD_REQUEST);
		assertEquals("search.invalid", e.getErrorCode());
		assertNull(e.getField());
		assertNull(e.getDetail());
	}

	@Test
	public void testRateLimited() throws Exception {
		assertEquals("search.unavailable", searchForStatus(HttpStatus.TOO_MANY_REQUESTS).getErrorCode());
	}

	@Test
	public void testGatewayTimeout() throws Exception {
		assertEquals("search.unavailable", searchForStatus(HttpStatus.GATEWAY_TIMEOUT).getErrorCode());
	}

	@Test
	public void testQueryTimeoutRemark() throws Exception {
		SearchModel searchModel = createModel();
		prepareResponse(searchModel, ResponseCreators.withResponse("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
				+ "<osm version=\"0.6\" generator=\"Overpass API\">\n"
				+ "<remark> runtime error: Query timed out in \"query\" at line 1 after 61 seconds. </remark>\n"
				+ "</osm>", createHeaders(MediaType.APPLICATION_XML)));
		assertEquals("search.unavailable", searchForException(searchModel).getErrorCode());
	}

	@Test
	public void testNotReachable() throws Exception {
		SearchModel searchModel = createModel();
		prepareResponse(searchModel, new ResponseCreator() {

			public ClientHttpResponse createResponse(ClientHttpRequest request) {
				throw new ResourceAccessException("Connection refused");
			}
		});
		assertEquals("search.unavailable", searchForException(searchModel).getErrorCode());
	}
}
