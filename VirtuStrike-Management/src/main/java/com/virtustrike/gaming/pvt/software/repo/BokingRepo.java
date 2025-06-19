package com.virtustrike.gaming.pvt.software.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.Boking;

@Repository
public interface BokingRepo   extends JpaRepository<Boking, Integer>{

}
