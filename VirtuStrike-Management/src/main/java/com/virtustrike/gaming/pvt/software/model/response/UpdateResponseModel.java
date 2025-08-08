package com.virtustrike.gaming.pvt.software.model.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UpdateResponseModel {
    private int id;
    private String name;
    private String status;
    private LocalDateTime updatedAt;
}