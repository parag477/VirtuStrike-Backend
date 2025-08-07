package com.virtustrike.gaming.pvt.software.security.model;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TokenClaim {
    private String firstName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private Integer userId;
    private List<String> roleList;
}