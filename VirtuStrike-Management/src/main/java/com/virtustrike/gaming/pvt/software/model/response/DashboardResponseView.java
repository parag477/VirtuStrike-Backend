package com.virtustrike.gaming.pvt.software.model.response;

import java.util.List;

import lombok.Data;

@Data
public class DashboardResponseView {
	private List<Integer> labels;
	private List<Integer> series;
}