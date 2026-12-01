/**
 * This file is part of Relation Analyzer for OSM.
 * Copyright (c) 2001 by Adrian Stabiszewski, as@grundid.de
 *
 * Relation Analyzer is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Relation Analyzer is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with Relation Analyzer.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.osmsurround.ra.search;

import java.util.List;

import org.osmsurround.ra.dao.Relation;

public class SearchResult {

	public static final int MAX_DISPLAY_AMOUNT = 100;

	private List<Relation> relations;
	private int totalAmount;
	private int displayAmount;

	public SearchResult(List<Relation> relations) {
		this(relations, relations.size());
	}

	public SearchResult(List<Relation> relations, int totalAmount) {
		this.totalAmount = totalAmount;
		this.displayAmount = Math.min(MAX_DISPLAY_AMOUNT, relations.size());
		this.relations = relations.subList(0, displayAmount);
	}

	public List<Relation> getRelations() {
		return relations;
	}

	public int getTotalAmount() {
		return totalAmount;
	}

	public int getDisplayAmount() {
		return displayAmount;
	}
}
