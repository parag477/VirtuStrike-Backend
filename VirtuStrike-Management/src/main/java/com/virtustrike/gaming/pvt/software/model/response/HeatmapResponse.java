package com.virtustrike.gaming.pvt.software.model.response;

import java.util.List;

import lombok.Data;

@Data
public class HeatmapResponse {
	private List<String> xAxis; // Slot times
	private List<String> yAxis; // Game names
	private List<List<Integer>> dataMatrix;
}