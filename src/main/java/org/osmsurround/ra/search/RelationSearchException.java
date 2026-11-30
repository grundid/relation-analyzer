package org.osmsurround.ra.search;

public class RelationSearchException extends RuntimeException {

	private final String errorCode;
	private final SearchField field;
	private final String detail;

	public RelationSearchException(String errorCode, SearchField field, String detail, Throwable cause) {
		super(errorCode, cause);
		this.errorCode = errorCode;
		this.field = field;
		this.detail = detail;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public SearchField getField() {
		return field;
	}

	public String getDetail() {
		return detail;
	}
}
