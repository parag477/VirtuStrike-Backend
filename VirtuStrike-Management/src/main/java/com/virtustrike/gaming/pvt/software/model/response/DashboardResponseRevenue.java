package com.virtustrike.gaming.pvt.software.model.response;

import java.util.List;

import lombok.Data;

@Data
public class DashboardResponseRevenue {
	private List<String> labels;
	private List<Number> series;
}