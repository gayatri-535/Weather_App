package com.example;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.DefaultServlet;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = 8080;
        Server server = new Server(port);

        // Resolve webapp directory:
        // 1) allow override with WEBAPP_DIR env var
        // 2) prefer the container layout /app/webapp when present
        // 3) fall back to the project-relative src/main/webapp for local runs
        String webappDir = System.getenv("WEBAPP_DIR");
        if (webappDir == null || webappDir.isEmpty()) {
            java.io.File containerPath = new java.io.File("/app/webapp");
            if (containerPath.exists()) {
                webappDir = containerPath.getAbsolutePath();
            } else {
                webappDir = new java.io.File("src/main/webapp").getAbsolutePath();
            }
        }
        if (!new java.io.File(webappDir).exists()) {
            System.err.println("Warning: webapp directory not found: " + webappDir);
        }

        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        context.setResourceBase(webappDir);

        // Serve static files directly from the configured web root.
        ServletHolder defaultServlet = new ServletHolder("default", DefaultServlet.class);
        defaultServlet.setInitParameter("dirAllowed", "false");
        defaultServlet.setInitParameter("resourceBase", webappDir);
        context.addServlet(defaultServlet, "/");
        context.setWelcomeFiles(new String[]{"index.html"});

        // Register our servlet (servlets moved into package com.example)
        ServletHolder weather = new ServletHolder(new MyServlet());
        context.addServlet(weather, "/weather");
        // Health check endpoint
        ServletHolder health = new ServletHolder(new HealthServlet());
        context.addServlet(health, "/health");

        server.setHandler(context);

        server.start();
        System.out.println("Server started at http://localhost:" + port);
        server.join();
    }
}