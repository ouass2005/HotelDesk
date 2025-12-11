package fr.ece.hoteldesk.util;

public class Session {

    private static int userId;
    private static String role;
    private static String userName;   // Pour afficher dans le dashboard

    public static void setCurrentUser(int id, String r) {
        userId = id;
        role = r;
    }

    public static int getUserId() {
        return userId;
    }

    public static String getRole() {
        return role;
    }

    public static void setUserName(String name) {
        userName = name;
    }

    public static String getUserName() {
        return userName;
    }
}