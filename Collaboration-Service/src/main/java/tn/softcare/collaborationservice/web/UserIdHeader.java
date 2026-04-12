package tn.softcare.collaborationservice.web;

/**
 * Reads {@code X-User-Id} forwarded by the API Gateway / Angular client so collaboration
 * data aligns with the logged-in user (used as doctor/staff id in this demo).
 */
public final class UserIdHeader {

    private static final long DEFAULT_DOCTOR_ID = 1L;

    private UserIdHeader() {
    }

    public static long doctorId(String xUserId) {
        if (xUserId == null || xUserId.isBlank()) {
            return DEFAULT_DOCTOR_ID;
        }
        try {
            return Long.parseLong(xUserId.trim());
        } catch (NumberFormatException e) {
            return DEFAULT_DOCTOR_ID;
        }
    }

    public static String userKey(String xUserId) {
        if (xUserId == null || xUserId.isBlank()) {
            return "anonymous";
        }
        return xUserId.trim();
    }
}
