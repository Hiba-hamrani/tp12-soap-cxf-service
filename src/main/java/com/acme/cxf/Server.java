package com.acme.cxf;

/**
 * Étape 5 — Démarre le serveur CXF embarqué (Jetty) avec l'endpoint public.
 * <p>
 * WSDL : http://localhost:8080/services/hello?wsdl
 */
public class Server {

    public static void main(String[] args) {
        String base = EndpointPublisher.baseUrl(EndpointPublisher.port());
        EndpointPublisher.publishHello(base);
        System.out.println("WSDL: " + base + "/hello?wsdl");
        System.out.println("Serveur démarré. Arrêter avec le bouton Stop d'IntelliJ.");
    }
}
