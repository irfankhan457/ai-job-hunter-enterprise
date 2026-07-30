package com.aijobhunter.common.security;

public final class Roles {

    public static final String PLATFORM_ADMIN = "PLATFORM_ADMIN";
    public static final String ORG_OWNER = "ORG_OWNER";
    public static final String ORG_ADMIN = "ORG_ADMIN";
    public static final String RECRUITER = "RECRUITER";
    public static final String CANDIDATE = "CANDIDATE";
    public static final String MEMBER = "MEMBER";

    public static final String HAS_ORG_ADMIN = "hasAnyRole('ORG_OWNER','ORG_ADMIN','PLATFORM_ADMIN')";
    public static final String HAS_ORG_MEMBER = "hasAnyRole('ORG_OWNER','ORG_ADMIN','RECRUITER','CANDIDATE','MEMBER','PLATFORM_ADMIN')";

    private Roles() {
    }
}
