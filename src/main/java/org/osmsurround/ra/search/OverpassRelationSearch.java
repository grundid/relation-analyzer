package org.osmsurround.ra.search;

import java.io.StringReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.bind.JAXB;

import org.osm.schema.Osm;
import org.osm.schema.OsmRelation;
import org.osm.schema.OsmTag;
import org.osmsurround.ra.dao.Relation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestOperations;
import org.springframework.web.util.HtmlUtils;

@Service
public class OverpassRelationSearch {

	private static final Charset UTF_8 = Charset.forName("UTF-8");
	private static final Pattern ERROR = Pattern.compile("Error</strong>: line (\\d+): ([^<]*)");
	private static final Pattern COUNT = Pattern.compile("<count[^>]*>.*?<tag k=\"relations\" v=\"(\\d+)\"", Pattern.DOTALL);

	private static final Comparator<Relation> ORDER = new Comparator<Relation>() {

		@Override
		public int compare(Relation r1, Relation r2) {
			int result = compareText(r1.getName(), r2.getName());
			if (result == 0)
				result = compareText(r1.getRelationType(), r2.getRelationType());
			if (result == 0)
				result = compareText(r1.getRoute(), r2.getRoute());
			return result;
		}

		private int compareText(String s1, String s2) {
			if (s1 == null)
				return s2 == null ? 0 : 1;
			return s2 == null ? -1 : s1.compareToIgnoreCase(s2);
		}
	};

	@Autowired
	private RestOperations restOperations;
	@Value("${overpassUrl}")
	private String overpassUrl;

	public SearchResult search(SearchModel searchModel) {
		OverpassQuery overpassQuery = new OverpassQuery(searchModel);
		String response;
		try {
			byte[] body = restOperations.getForObject(overpassUrl + "?data={data}", byte[].class,
					overpassQuery.getQuery());
			response = body == null ? null : new String(body, UTF_8);
		}
		catch (HttpClientErrorException e) {
			if (e.getStatusCode() == HttpStatus.BAD_REQUEST)
				throw createInvalidPatternException(overpassQuery, e);
			throw new RelationSearchException("search.unavailable", null, null, e);
		}
		catch (RestClientException e) {
			throw new RelationSearchException("search.unavailable", null, null, e);
		}
		if (response == null || response.contains("<remark>"))
			throw new RelationSearchException("search.unavailable", null, null, null);
		List<Relation> relations = createRelations(JAXB.unmarshal(new StringReader(response), Osm.class));
		Matcher matcher = COUNT.matcher(response);
		return new SearchResult(relations, matcher.find() ? Integer.parseInt(matcher.group(1)) : relations.size());
	}

	private RelationSearchException createInvalidPatternException(OverpassQuery overpassQuery,
			HttpClientErrorException e) {
		Matcher matcher = ERROR.matcher(e.getResponseBodyAsString());
		if (matcher.find()) {
			SearchField field = overpassQuery.getFieldAtLine(Integer.parseInt(matcher.group(1)));
			String detail = HtmlUtils.htmlUnescape(matcher.group(2)).trim();
			return new RelationSearchException("search.invalid", field, detail, e);
		}
		return new RelationSearchException("search.invalid", null, null, e);
	}

	private List<Relation> createRelations(Osm osm) {
		List<Relation> relations = new ArrayList<Relation>(osm.getRelation().size());
		for (OsmRelation osmRelation : osm.getRelation()) {
			Relation relation = new Relation();
			relation.setRelationId(osmRelation.getId().longValue());
			for (OsmTag tag : osmRelation.getTag()) {
				if ("type".equals(tag.getK()))
					relation.setRelationType(tag.getV());
				else if ("name".equals(tag.getK()))
					relation.setName(tag.getV());
				else if ("route".equals(tag.getK()))
					relation.setRoute(tag.getV());
				else if ("ref".equals(tag.getK()))
					relation.setRef(tag.getV());
				else if ("network".equals(tag.getK()))
					relation.setNetwork(tag.getV());
				else if ("operator".equals(tag.getK()))
					relation.setOperator(tag.getV());
			}
			relations.add(relation);
		}
		Collections.sort(relations, ORDER);
		return relations;
	}
}
