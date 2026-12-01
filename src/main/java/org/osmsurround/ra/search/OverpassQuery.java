package org.osmsurround.ra.search;

import java.util.List;

public class OverpassQuery {

	private static final String HEADER = "[out:xml][timeout:60];\nrelation\n";
	private static final int FIRST_FILTER_LINE = 3;

	private final List<SearchField> fields;
	private final String query;

	public OverpassQuery(SearchModel searchModel) {
		fields = SearchField.getFilledFields(searchModel);
		StringBuilder sb = new StringBuilder(HEADER);
		for (SearchField field : fields)
			sb.append(field.createFilter(field.getValue(searchModel))).append("\n");
		sb.append(";\nout count;\nout tags ").append(SearchResult.MAX_DISPLAY_AMOUNT).append(";");
		query = sb.toString();
	}

	public String getQuery() {
		return query;
	}

	public SearchField getFieldAtLine(int line) {
		int index = line - FIRST_FILTER_LINE;
		return index >= 0 && index < fields.size() ? fields.get(index) : null;
	}
}
