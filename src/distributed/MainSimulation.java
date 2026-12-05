package distributed;
import static distributed.DatabaseClient.*;
import static distributed.ReplicaServer.*;
public class MainSimulation {
    public static void main(String[] args) throws Exception {
        DatabaseClient.connect();
        ReplicaServer server = new ReplicaServer();
        UpdatePropagator propagator = new UpdatePropagator();
        propagator.start();
        long total = 0;
        for (int essai = 1; essai <= 5; essai++) {
            System.out.println("===== Essai " + essai + " =====");
            resetData();
            // 1. Update sur A
            server.updateUserOnA();
            long debut = System.currentTimeMillis();   // on lance le chrono
            // 2. Lecture immédiate sur B
            System.out.println("-- Lecture immédiate --");
            server.readFromB();
            // 3. Attendre la propagation (on vérifie toutes les 100 ms)
            while (!readEmail(connB).equals(readEmail(connA))) {
                Thread.sleep(100);
            }
            long delai = System.currentTimeMillis() - debut;   // on arrête le chrono
            // 4. Lecture sur B
            System.out.println("-- Lecture après propagation --");
            server.readFromB();
            System.out.println("Délai de convergence : " + delai + " ms");
            total = total + delai;
        }
        System.out.println("===== Délai moyen : " + (total / 5) + " ms =====");
        System.exit(0);
    }
}