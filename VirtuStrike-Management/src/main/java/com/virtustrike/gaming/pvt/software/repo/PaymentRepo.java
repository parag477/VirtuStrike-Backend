package com.virtustrike.gaming.pvt.software.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.Payment;

@Repository
public interface PaymentRepo extends JpaRepository<Payment, Integer> {

}