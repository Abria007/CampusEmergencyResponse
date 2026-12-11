
package com.campus;

import com.campus.emergency.database.DatabaseInitializer;

public class Main {

    public static void main(String[] args) {

        try {
            System.out.println("Starting Campus Emergency Response System...");

            // Initialize the database and create required tables.
            DatabaseInitializer.createTables();

            System.out.println("Database initialized successfully.");

            // Application startup completed.
            System.out.println("Campus Emergency Response System is ready.");

        } catch (Exception e) {
            System.err.println(
                    "Failed to start Campus Emergency Response System."
            );

            e.printStackTrace();
            System.exit(1);
        }
    }
}
