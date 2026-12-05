package distributed;
import java.sql.*;
import java.util.Random;

import static distributed.DatabaseClient.*;
public class UpdatePropagator extends Thread {
    @Override
    public void run() {
        while(true) {
            try {
                Thread.sleep(5000);
                int latency = new Random().nextInt(3000); // 0–3 sec
                Thread.sleep(latency);
                propagate();
            } catch(Exception e) {
            }
        }
    }
    private void propagate() throws Exception {
        System.out.println("Propagation vers B...");
        // copier la ligne de A vers B
        ResultSet rs = connA.createStatement()
                .executeQuery("SELECT * FROM user_profile WHERE id=1");
        if(rs.next()) {
            PreparedStatement st = connB.prepareStatement("UPDATE user_profile SET name=?, email=?, version=? WHERE id=1");
            st.setString(1, rs.getString("name"));
            st.setString(2, rs.getString("email"));
            st.setInt(3, rs.getInt("version"));
            st.executeUpdate();
        }
    }
}