package com.virtustrike.gaming.pvt.software.constants;

import lombok.Getter;

@Getter
public enum UserStatusEnum {

	ACTIVE(0,"Active"),DE_ACTIVE(1,"De-Active");
	
	private final int id;
	private final String name;
	
	private UserStatusEnum(int id, String name) {
		this.id =id;
		this.name =name;
		}
	public static String getName(int id) {
		UserStatusEnum[] values= UserStatusEnum.values();
		
			for (UserStatusEnum userStatusEnum : values) {
				if(userStatusEnum.getId()==id) {
					return userStatusEnum.getName();
				}
			}
			return null;
	}

	public static UserStatusEnum getValue(int id) {
		UserStatusEnum[] values= UserStatusEnum.values();
		
		for (UserStatusEnum userStatusEnum : values) {
			if(userStatusEnum.getId()==id) {
				return userStatusEnum;
			}
		}
		return null;
	}
}