package edu.csc3374.translator;

import java.io.IOException;
import java.net.URI;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

public class Main {
    public static final String BASE_URI = "http://0.0.0.0:8080/";

    public static void main(String[] args) throws IOException, InterruptedException {
        ResourceConfig config = new ResourceConfig()
                .packages("edu.csc3374.translator")
                .register(BasicAuthFilter.class)
                .register(CorsFilter.class);

        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), config);
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdownNow));
        System.out.println("Translator service is running at " + BASE_URI);
        System.out.println("Use basic auth username=student password=translator123");
        Thread.currentThread().join();
    }
}
