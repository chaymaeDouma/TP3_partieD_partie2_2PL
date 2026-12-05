package distributed;

import java.sql.*;
import static distributed.DatabaseClient.*;

public class ReplicaServer {

    public void updateUserOnA() throws Exception {
        String sql = "UPDATE user_profile SET email=?, version=version+1 WHERE id=1";
        PreparedStatement st = connA.prepareStatement(sql);
        st.setString(1, "alice_new@mail.com");
        st.executeUpdate();
    }

    public void readFromB() throws Exception {
        ResultSet rs = connB.createStatement().executeQuery(
                "SELECT * FROM user_profile WHERE id=1");
        while (rs.next()) {
            System.out.println("[B] Email répliqué : " + rs.getString("email"));
        }
    }

    int lamportClock = 0;
    public int incrementClock() {
        return ++lamportClock;
    }
    public void receiveEvent(int remoteClock) {
        lamportClock = Math.max(lamportClock, remoteClock) + 1;
    }
    public static void resetData() throws Exception {
        String sql = "UPDATE user_profile SET email='alice@mail.com', version=1 WHERE id=1";
        connA.createStatement().executeUpdate(sql);
        connB.createStatement().executeUpdate(sql);
    }
    public static void updateEmailOn(Connection c, String email) throws Exception {
        PreparedStatement st = c.prepareStatement(
                "UPDATE user_profile SET email=?, version=version+1 WHERE id=1");
        st.setString(1, email);
        st.executeUpdate();
    }
    public static void show(String nom, Connection c) throws Exception {
        ResultSet rs = c.createStatement().executeQuery(
                "SELECT email, version FROM user_profile WHERE id=1");
        if (rs.next()) {
            System.out.println("[" + nom + "] email=" + rs.getString("email")
                    + " | version=" + rs.getInt("version"));
        }
    }

    // ===== 3.6 : écriture SANS verrou =====
    public static void updateEmail(String email) {
        try {
            // 1. lire la version actuelle
            ResultSet rs = connA.createStatement().executeQuery(
                    "SELECT version FROM user_profile WHERE id=1");
            rs.next();
            int v = rs.getInt("version");
            Thread.sleep(100); // petite pause pour que les deux threads se croisent
            // 2. écrire le nouvel email et la nouvelle version
            PreparedStatement st = connA.prepareStatement(
                    "UPDATE user_profile SET email=?, version=? WHERE id=1");
            st.setString(1, email);
            st.setInt(2, v + 1);
            st.executeUpdate();
            System.out.println(Thread.currentThread().getName()
                    + " a lu version " + v + " -> écrit " + email + " version " + (v + 1));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== 3.6 : écriture AVEC verrou Java (code du TP) =====
    private static final Object lock = new Object();

    public static void updateEmailSynchronized(String email) {
        synchronized (lock) {
            updateEmail(email);
        }
    }
    // 3.7 : retourne l'email d'un serveur (pour comparer A et B)
    public static String readEmail(Connection c) throws Exception {
        ResultSet rs = c.createStatement().executeQuery(
                "SELECT email FROM user_profile WHERE id=1");
        rs.next();
        return rs.getString("email");
    }
}