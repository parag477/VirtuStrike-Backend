package com.virtustrike.gaming.pvt.software.constants;

import lombok.Getter;

@Getter
public enum UserEnumStatus {
	
  ACTIVE(0,"Active"),DE_ACTIVE(1,"De-Active");
	private final int id;
	private final String name;
	
	UserEnumStatus(int id, String name) {
	this.id =id;
	this.name =name;
	}

	public static String getName(int id) {
		UserEnumStatus[] values= UserEnumStatus.values();
		
			for (UserEnumStatus userEnumStatus : values) {
				if(userEnumStatus.getId()==id) {
					return userEnumStatus.getName();
				}
			}
			return null;
	}

	public static UserEnumStatus getValue(int id) {
		UserEnumStatus[] values= UserEnumStatus.values();
		
		for (UserEnumStatus userEnumStatus : values) {
			if(userEnumStatus.getId()==id) {
				return userEnumStatus;
			}
		}
		return null;
	}
}