package com.virtustrike.gaming.pvt.software.security;

public class SecurityUrlProvider {

    public static final String[] WHITE_LIST = {
        // User registration & OTP login
        "/user/sign-up",
        "/otp/sign-in/request",
        "/otp/sign-in/verify",
        "/otp/forgot-password/request",
        "/otp/forgot-password/verify",

        // Game browsing for all users (unauthenticated)
        "admin/sign-in",
        "/admin/game/FindAllGamesUser",
        "/admin/game/FindById/**",
        "/admin/game/getAllGames",

        // Contact form for users
        "/contactUs/AddContact",

        // Media files (images, videos)
        "/media/images/**",     
        "/media/videos/**",     

        // Swagger API docs (for development/testing)
        "/v3/api-docs/**",
        "/swagger-ui/**",
        "/swagger-ui.html",

        "/virtustrike-management-api-local/user/sign-up",
        "/virtustrike-management-api-local/otp/sign-in/request",
        "/virtustrike-management-api-local/otp/sign-in/verify",
        "/virtustrike-management-api-local/otp/forgot-password/request",
        "/virtustrike-management-api-local/otp/forgot-password/verify",

        "/virtustrike-management-api-local/admin/sign-in",
        "/virtustrike-management-api-local/admin/game/FindAllGamesUser",
        "/virtustrike-management-api-local/admin/game/FindById/**",
        "/virtustrike-management-api-local/admin/game/getAllGames",

        "/virtustrike-management-api-local/contactUs/AddContact",

        "/virtustrike-management-api-local/media/images/**",
        "/virtustrike-management-api-local/media/videos/**",

        "/virtustrike-management-api-local/v3/api-docs/**",
        "/virtustrike-management-api-local/swagger-ui/**",
        "/virtustrike-management-api-local/swagger-ui.html",
        "/error",
        "/virtustrike-management-api-local/error"

    };
}