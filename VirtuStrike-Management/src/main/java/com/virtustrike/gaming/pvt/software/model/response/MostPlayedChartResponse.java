package com.virtustrike.gaming.pvt.software.model.response;

import java.util.List;

import lombok.Data;

@Data
public class MostPlayedChartResponse {
	private List<String> labels;
	private List<Number> playCountSeries;
	private List<Number> revenueSeries;

	public MostPlayedChartResponse(List<String> labels, List<Number> playCountSeries, List<Number> revenueSeries) {
		this.labels = labels;
		this.playCountSeries = playCountSeries;
		this.revenueSeries = revenueSeries;
	}
}