package com.virtustrike.gaming.pvt.software.service;

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SmsService {

    @Value("${msg91.authkey}")
    private String authKey;

    @Value("${msg91.templateid}")
    private String templateId;

    /**
     * Sends OTP to the provided mobile number using MSG91 API.
     *
     * @param mobileNumber Mobile number (10-digit) without country code
     * @throws Exception if sending fails
     */
    public void sendOtp(String mobileNumber) throws Exception {
        HttpResponse<JsonNode> response = Unirest.post("https://api.msg91.com/api/v5/otp")
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .body("{\n" +
                        "  \"template_id\": \"" + templateId + "\",\n" +
                        "  \"mobile\": \"91" + mobileNumber + "\",\n" +
                        "  \"authkey\": \"" + authKey + "\",\n" +
                        "  \"otp_length\": 6\n" +
                        "}")
                .asJson();

        if (response.getStatus() != 200) {
            log.error("Failed to send OTP. Status: {}, Response: {}", response.getStatus(), response.getBody());
            throw new Exception("OTP sending failed. Please try again.");
        }

        log.info("OTP successfully sent to mobile: {}", mobileNumber);
    }

    /**
     * Verifies the OTP entered by the user.
     *
     * @param mobileNumber Mobile number (10-digit) without country code
     * @param otp OTP entered by user
     * @return true if OTP is correct, false otherwise
     */
    public boolean verifyOtp(String mobileNumber, String otp) {
        try {
            HttpResponse<JsonNode> response = Unirest.get("https://api.msg91.com/api/v5/otp/verify")
                    .queryString("authkey", authKey)
                    .queryString("mobile", "91" + mobileNumber)
                    .queryString("otp", otp)
                    .asJson();

            log.info("Verifying OTP for mobile: {}", mobileNumber);
            log.debug("MSG91 Verify Response: {}", response.getBody());

            if (response.getStatus() == 200) {
                String type = response.getBody().getObject().optString("type");
                String message = response.getBody().getObject().optString("message");

                if ("success".equalsIgnoreCase(type)) {
                    log.info("OTP verified successfully for mobile: {}", mobileNumber);
                    return true;
                } else {
                    log.warn("OTP verification failed: {}", message);
                    return false;
                }
            } else {
                log.error("HTTP error while verifying OTP. Status: {}", response.getStatus());
                return false;
            }
        } catch (Exception e) {
            log.error("Exception during OTP verification: {}", e.getMessage(), e);
            return false;
        }
    }
}