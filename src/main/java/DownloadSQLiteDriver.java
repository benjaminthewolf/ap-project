import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;

public class DownloadSQLiteDriver {
    public static void main(String[] args) throws Exception {
        String jarUrl = "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.1.0/sqlite-jdbc-3.45.1.0.jar";
        String localPath = "lib/sqlite-jdbc-3.45.1.0.jar";

        System.out.println("Downloading SQLite JDBC driver...");

        // Create lib directory if it doesn't exist
        new File("lib").mkdirs();

        // Download the JAR
        try (InputStream in = new URL(jarUrl).openStream();
             FileOutputStream out = new FileOutputStream(localPath)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }

        System.out.println("Download complete: " + new File(localPath).getAbsolutePath());
        System.out.println("Please add this JAR to your project classpath!");

        // Instructions for IntelliJ
        System.out.println("\n=== INTELLIJ INSTRUCTIONS ===");
        System.out.println("1. Go to File → Project Structure (Ctrl+Alt+Shift+S)");
        System.out.println("2. Select 'Libraries' on the left");
        System.out.println("3. Click '+' → 'Java'");
        System.out.println("4. Navigate to the 'lib' folder in your project");
        System.out.println("5. Select the downloaded JAR file");
        System.out.println("6. Click 'OK' → 'Apply' → 'OK'");
        System.out.println("7. Re-run your HallManagementApp");
    }
}