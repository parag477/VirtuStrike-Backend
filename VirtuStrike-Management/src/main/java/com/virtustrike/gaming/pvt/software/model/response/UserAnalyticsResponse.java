package com.virtustrike.gaming.pvt.software.model.response;

import lombok.Data;

@Data
public class UserAnalyticsResponse {

	private int totalUsers;

	public UserAnalyticsResponse(int totalUsers, int playedUsers) {
		super();
		this.totalUsers = totalUsers;
		this.playedUsers = playedUsers;
	}

	private int playedUsers;
}