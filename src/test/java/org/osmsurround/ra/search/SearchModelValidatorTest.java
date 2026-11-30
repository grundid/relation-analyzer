package org.osmsurround.ra.search;

import static org.junit.Assert.*;

import org.junit.Test;

public class SearchModelValidatorTest {

	private boolean isValid(String name, String route) {
		SearchModel searchModel = new SearchModel();
		searchModel.setName(name);
		searchModel.setRoute(route);
		return new SearchModelValidator().isValid(searchModel, null);
	}

	@Test
	public void testRejected() throws Exception {
		for (String value : new String[] { null, "", "   ", ".", "..", ".*", ".+", ".?", ".{3}", ".{2,}", ".{,3}",
				".{1,5}", ".*.+.{2,4}", " .{3} " }) {
			assertFalse("'" + value + "'", isValid(value, null));
			assertFalse("'" + value + "'", isValid(null, value));
		}
	}

	@Test
	public void testAccepted() throws Exception {
		for (String value : new String[] { "rhein", "rhein.*radweg", ".*radweg", ".{3}weg", "a.{1,2}", ".+a", "%",
				"*" }) {
			assertTrue("'" + value + "'", isValid(value, null));
			assertTrue("'" + value + "'", isValid(null, value));
		}
	}

	@Test
	public void testMatchAllNextToValidField() throws Exception {
		assertTrue(isValid("rhein", ".*"));
	}
}
