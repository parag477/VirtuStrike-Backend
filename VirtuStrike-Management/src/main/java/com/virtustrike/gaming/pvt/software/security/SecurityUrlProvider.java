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
        "/swagger-ui.html"
    };
}