package org.osmsurround.ra.search;

import static org.junit.Assert.*;

import java.util.Collections;

import org.junit.Test;
import org.osmsurround.ra.dao.Relation;
import org.osmsurround.ra.taginfo.TagInfoService;
import org.osmsurround.ra.taginfo.TagInfos;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.servlet.ModelAndView;

public class SearchRelationControllerTest {

	private ModelAndView search(final RelationSearchException exception) {
		SearchRelationController controller = new SearchRelationController();
		ReflectionTestUtils.setField(controller, "relationSearch", new OverpassRelationSearch() {

			@Override
			public SearchResult search(SearchModel searchModel) {
				if (exception != null)
					throw exception;
				return new SearchResult(Collections.singletonList(new Relation()), 169237);
			}
		});
		ReflectionTestUtils.setField(controller, "tagInfoService", new TagInfoService() {

			@Override
			public TagInfos getTagInfos() {
				return new TagInfos();
			}
		});
		SearchModel searchModel = new SearchModel();
		searchModel.setRoute("rhein(");
		return controller.get(searchModel, new BeanPropertyBindingResult(searchModel, "searchModel"));
	}

	@Test
	public void testResult() throws Exception {
		ModelAndView modelAndView = search(null);
		SearchResult result = (SearchResult)modelAndView.getModel().get("result");
		assertEquals(169237, result.getTotalAmount());
		assertEquals(1, result.getDisplayAmount());
		assertNull(modelAndView.getModel().get("searchError"));
	}

	@Test
	public void testInvalidPatternInField() throws Exception {
		ModelAndView modelAndView = search(new RelationSearchException("search.invalid", SearchField.ROUTE,
				"static error: Invalid regular expression: \"^(rhein()\"", null));
		assertEquals(0, ((SearchResult)modelAndView.getModel().get("result")).getTotalAmount());
		assertEquals("search.invalid", modelAndView.getModel().get("searchError"));
		assertEquals("label.route", modelAndView.getModel().get("searchErrorField"));
		assertEquals("static error: Invalid regular expression: \"^(rhein()\"",
				modelAndView.getModel().get("searchErrorDetail"));
	}

	@Test
	public void testUnavailable() throws Exception {
		ModelAndView modelAndView = search(new RelationSearchException("search.unavailable", null, null, null));
		assertEquals("search.unavailable", modelAndView.getModel().get("searchError"));
		assertNull(modelAndView.getModel().get("searchErrorField"));
	}
}
