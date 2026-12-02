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
		AnalyzerContext analyzerContext = helperService.createGraphContext(TestUtils.RELATION_11118267_DISCONNECTED);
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
		assertEquals("Graph 1 (1.061)\n"
				+ "  End Node Id: 13262556668\n    Closest Nodes: 4449137431 (0.040) 13188951698 (0.580) 1473008299 (0.588)\n"
				+ "  End Node Id: 863095540\n    Closest Nodes: 13262556668 (0.628) 4449137431 (0.641) 13188951698 (1.172)\n"
				+ "Graph 2 (1.585)\n"
				+ "  End Node Id: 13749130774\n    Closest Nodes: 13188951698 (0.513) 1473008299 (0.518) 13262556668 (0.670)\n"
				+ "  End Node Id: 3027726878\n    Closest Nodes: 1473008299 (0.845) 13188951698 (0.852) 13749130774 (0.989)\n"
				+ "  End Node Id: 1473008299\n    Closest Nodes: 13188951698 (0.009) 13749130774 (0.518) 4449137431 (0.560)\n"
				+ "Graph 3 (0.820)\n"
				+ "  End Node Id: 4449137431\n    Closest Nodes: 13262556668 (0.040) 13188951698 (0.552) 1473008299 (0.560)\n"
				+ "  End Node Id: 13188951698\n    Closest Nodes: 1473008299 (0.009) 13749130774 (0.513) 4449137431 (0.552)\n",
				sb.toString());
	}
}
