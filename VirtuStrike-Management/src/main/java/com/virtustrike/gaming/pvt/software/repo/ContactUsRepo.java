package com.virtustrike.gaming.pvt.software.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.ContactUs;

@Repository 
public interface ContactUsRepo extends JpaRepository<ContactUs, Integer> {

}
