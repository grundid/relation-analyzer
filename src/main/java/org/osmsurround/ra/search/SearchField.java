package org.osmsurround.ra.search;

import java.util.ArrayList;
import java.util.List;

import org.springframework.util.StringUtils;

public enum SearchField {

	RELATION_TYPE("type", "label.type", true) {

		@Override
		public String getValue(SearchModel searchModel) {
			return searchModel.getRelationType();
		}
	},
	NAME("name", "label.name", false) {

		@Override
		public String getValue(SearchModel searchModel) {
			return searchModel.getName();
		}
	},
	ROUTE("route", "label.route", true) {

		@Override
		public String getValue(SearchModel searchModel) {
			return searchModel.getRoute();
		}
	},
	REF("ref", "label.ref", true) {

		@Override
		public String getValue(SearchModel searchModel) {
			return searchModel.getRef();
		}
	},
	NETWORK("network", "label.network", true) {

		@Override
		public String getValue(SearchModel searchModel) {
			return searchModel.getNetwork();
		}
	},
	OPERATOR("operator", "label.operator", true) {

		@Override
		public String getValue(SearchModel searchModel) {
			return searchModel.getOperator();
		}
	};

	private final String key;
	private final String labelCode;
	private final boolean anchored;

	private SearchField(String key, String labelCode, boolean anchored) {
		this.key = key;
		this.labelCode = labelCode;
		this.anchored = anchored;
	}

	public abstract String getValue(SearchModel searchModel);

	public String getLabelCode() {
		return labelCode;
	}

	public String createFilter(String value) {
		return "[\"" + key + "\"~\"" + (anchored ? "^(" + value + ")" : value) + "\",i]";
	}

	public static List<SearchField> getFilledFields(SearchModel searchModel) {
		List<SearchField> fields = new ArrayList<SearchField>();
		for (SearchField field : values()) {
			if (StringUtils.hasText(field.getValue(searchModel)))
				fields.add(field);
		}
		return fields;
	}
}
