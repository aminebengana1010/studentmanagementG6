package UI;

import api.ApiServer;
import Database.DataSeeder;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.sql.SQLException;

public class InterfaceLauncher {
    public static void main(String[] args) {
        try {
            System.out.println("[STARTUP] Initializing database...");
            DataSeeder.seedData();

            System.out.println("[STARTUP] Starting API/UI server on port 9000...");
            ApiServer server = new ApiServer(9000);
            server.start();

            Thread.sleep(1000);

            System.out.println("[STARTUP] Opening browser...");
            ouvrirInterface(server.getUiUrl());
        } catch (SQLException | IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static void ouvrirInterface(String url) {
        try {
            Desktop.getDesktop().browse(URI.create(url));
        } catch (IOException exception) {
            System.out.println("Impossible d'ouvrir l'interface: " + exception.getMessage());
        }
    }
}
