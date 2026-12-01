package org.osmsurround.ra.search;

import static org.junit.Assert.*;

import org.junit.Test;

public class OverpassQueryTest {

	@Test
	public void testNameOnly() throws Exception {
		SearchModel searchModel = new SearchModel();
		searchModel.setName("rhein.*radweg");
		assertEquals("[out:xml][timeout:60];\nrelation\n[\"name\"~\"rhein.*radweg\",i]\n;\nout count;\nout tags 100;",
				new OverpassQuery(searchModel).getQuery());
	}

	@Test
	public void testAllFields() throws Exception {
		SearchModel searchModel = new SearchModel();
		searchModel.setName("rhein");
		searchModel.setRelationType("route");
		searchModel.setRoute("bic|foot");
		searchModel.setRef("E1");
		searchModel.setNetwork("ncn");
		searchModel.setOperator("DB");
		assertEquals("[out:xml][timeout:60];\nrelation\n" + "[\"type\"~\"^(route)\",i]\n" + "[\"name\"~\"rhein\",i]\n"
				+ "[\"route\"~\"^(bic|foot)\",i]\n" + "[\"ref\"~\"^(E1)\",i]\n" + "[\"network\"~\"^(ncn)\",i]\n"
				+ "[\"operator\"~\"^(DB)\",i]\n" + ";\nout count;\nout tags 100;", new OverpassQuery(searchModel).getQuery());
	}

	@Test
	public void testEmptyFieldsSkipped() throws Exception {
		SearchModel searchModel = new SearchModel();
		searchModel.setName("");
		searchModel.setRoute("   ");
		searchModel.setNetwork("ncn");
		assertEquals("[out:xml][timeout:60];\nrelation\n[\"network\"~\"^(ncn)\",i]\n;\nout count;\nout tags 100;",
				new OverpassQuery(searchModel).getQuery());
	}

	@Test
	public void testInputPassedAsTyped() throws Exception {
		SearchModel searchModel = new SearchModel();
		searchModel.setName("st\\\\. \\\"x");
		assertEquals("[out:xml][timeout:60];\nrelation\n[\"name\"~\"st\\\\. \\\"x\",i]\n;\nout count;\nout tags 100;",
				new OverpassQuery(searchModel).getQuery());
	}

	@Test
	public void testFieldAtLine() throws Exception {
		SearchModel searchModel = new SearchModel();
		searchModel.setName("rhein");
		searchModel.setRoute("bic");
		OverpassQuery overpassQuery = new OverpassQuery(searchModel);
		assertNull(overpassQuery.getFieldAtLine(2));
		assertEquals(SearchField.NAME, overpassQuery.getFieldAtLine(3));
		assertEquals(SearchField.ROUTE, overpassQuery.getFieldAtLine(4));
		assertNull(overpassQuery.getFieldAtLine(5));
	}
}
