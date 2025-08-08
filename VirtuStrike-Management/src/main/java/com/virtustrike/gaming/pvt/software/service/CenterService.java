package com.virtustrike.gaming.pvt.software.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.entity.Center;
import com.virtustrike.gaming.pvt.software.repo.CenterRepo;

@Service
public class CenterService {

	@Autowired
	private CenterRepo centerRepo;

	public List<Center> getAllCenters() {
		return centerRepo.findAll();
	}
}