package org.osmsurround.ra.report;

import static org.junit.Assert.*;

import java.util.Locale;

import org.junit.Test;
import org.osmsurround.ra.TestBase;
import org.osmsurround.ra.TestUtils;
import org.osmtools.ra.context.AnalyzerContext;
import org.springframework.beans.factory.annotation.Autowired;

public class ReportServiceTest extends TestBase {

	@Autowired
	private ReportService reportService;

	@Test
	public void testGenerateReport() throws Exception {

		AnalyzerContext analyzerContext = helperService.createGraphContext(TestUtils.RELATION_959757_LINE_10);

		Report report = reportService.generateReport(analyzerContext);
		assertNotNull(report);
		assertNotNull(report.getRelationRating());
		assertNotNull(report.getRelationInfo());
		assertNotNull(report.getReportItems());

		assertEquals(1, report.getReportItems().size());

		ReportItem reportItem = report.getReportItems().get(0);

		assertEquals(2, reportItem.getEndNodeDistances().size());

		assertEquals(17.732, report.getRelationInfo().getLength(), 0.001);
	}

	@Test
	public void testGenerateReportDisconnected() throws Exception {
		AnalyzerContext analyzerContext = helperService.createGraphContext(TestUtils.RELATION_2193374_DISCONNECTED);
		Report report = reportService.generateReport(analyzerContext);
		assertEquals(Rating.DISCONNECTED, report.getRelationRating().getRating());
		StringBuilder sb = new StringBuilder();
		int graph = 0;
		for (ReportItem reportItem : report.getReportItems()) {
			sb.append(String.format(Locale.US, "Graph %d (%.3f)\n", ++graph, reportItem.getLength()));
			for (EndNodeDistances endNode : reportItem.getEndNodeDistances()) {
				sb.append("  End Node Id: ").append(endNode.getNode().getId()).append("\n    Closest Nodes:");
				for (NodeDistance distanceNode : endNode.getDistances())
					sb.append(String.format(Locale.US, " %d (%.3f)", distanceNode.getNode().getId(),
							distanceNode.getDistance()));
				sb.append("\n");
			}
		}
		assertEquals("Graph 1 (30.597)\n"
				+ "  End Node Id: 10016785631\n    Closest Nodes: 10016785654 (0.040) 519478737 (1.694) 11428632164 (1.708)\n"
				+ "  End Node Id: 1760323616\n    Closest Nodes: 10016785631 (13.175) 10016785654 (13.201) 2346717683 (13.956)\n"
				+ "Graph 2 (2.182)\n"
				+ "  End Node Id: 10016785654\n    Closest Nodes: 10016785631 (0.040) 519478737 (1.655) 11428632164 (1.669)\n"
				+ "  End Node Id: 519478737\n    Closest Nodes: 11428632164 (0.019) 10016785654 (1.655) 10016785631 (1.694)\n"
				+ "Graph 3 (2.886)\n"
				+ "  End Node Id: 11428632164\n    Closest Nodes: 519478737 (0.019) 10016785654 (1.669) 10016785631 (1.708)\n"
				+ "  End Node Id: 2346717683\n    Closest Nodes: 1389416769 (0.982) 10016405174 (2.250) 519478737 (2.342)\n"
				+ "Graph 4 (1.354)\n"
				+ "  End Node Id: 1389416769\n    Closest Nodes: 2346717683 (0.982) 10016405174 (1.271) 519475459 (1.702)\n"
				+ "  End Node Id: 10016405174\n    Closest Nodes: 519475459 (0.618) 1389416769 (1.271) 2346717683 (2.250)\n"
				+ "Graph 5 (3.445)\n"
				+ "  End Node Id: 519475459\n    Closest Nodes: 10016405174 (0.618) 1389416769 (1.702) 2346717683 (2.672)\n"
				+ "  End Node Id: 519476440\n    Closest Nodes: 519475459 (3.070) 10016405174 (3.672) 1389416769 (4.680)\n",
				sb.toString());
	}
}
