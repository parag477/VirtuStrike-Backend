package com.virtustrike.gaming.pvt.software.model.response;

import java.util.List;

import lombok.Data;

@Data
public class UserEngagementChartResponse {
	private List<String> labels; // e.g. ["Today", "This Week", "This Month", "This Year"]
	private List<Integer> loginSeries; // Users who logged in
	private List<Integer> playSeries; // Users who played a game

	public UserEngagementChartResponse(List<String> labels, List<Integer> loginSeries, List<Integer> playSeries) {
		super();
		this.labels = labels;
		this.loginSeries = loginSeries;
		this.playSeries = playSeries;
	}
}