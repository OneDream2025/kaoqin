package com.attendance.dto;

import lombok.Data;
import java.time.LocalTime;

@Data
public class CheckinResponse {

    private Long id;
    private String checkinTime;
    private String checkoutTime;
    private String checkinStatus;
    private String checkoutStatus;
    private String checkinMethod;
    private String checkoutMethod;
    private Boolean isLate;
    private Boolean isEarly;
    private Integer workDuration;
    private String message;
}
