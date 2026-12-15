package com.ticket_booking.enums;


public final class RedisKey {
    private RedisKey(){}

    //Jwt
    public static final String BLACKLIST_PREFIX = "jwt:blacklist:";
    public static final String AUTH_PRINCIPAL = "auth:principal:";

    //User
    public static final String USER_BY_ID = "user:id:";
    public static final String USER_BY_EMAIL = "user:email:";

    // login

    public static final String LOGIN_FAIL_EMAIL = "login-fail:email:";
    public static final String LOGIN_FAIL_IP = "login-fail:ip";

    // user security
    public static final String USER_SECURITY_BY_ID = "user-security:id:";
    public static final String RECORD_LOGIN_FAILURES = "record_login_failures:";

    // cinema
    public static final String CINEMA_CENTER_BY_ID = "cinema-center:id:";
    public static final String CINEMA_CENTER_BY_NAME = "cinema-center:name:";
    public static final String ALL_CINEMA_CENTERS_KEY = "cinema-center:all";
    
    public static final String CINEMA_ROOM_BY_ID = "cinema-room:%s:%s";
    public static String cinemaRoomById(Long centerId, Long id) {
        return String.format(CINEMA_ROOM_BY_ID, centerId, id);
    }
}
