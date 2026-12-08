package com.acme.cxf;

/**
 * Étape 10 — Démarre les DEUX endpoints dans le même serveur :
 * <ul>
 *     <li>public : http://localhost:8080/services/hello?wsdl</li>
 *     <li>sécurisé (UsernameToken student/secret123) :
 *     http://localhost:8080/services/hello-secure?wsdl</li>
 * </ul>
 * Arrêter {@link Server} avant de lancer cette classe (même port 8080).
 */
public class SecureServer {

    public static void main(String[] args) {
        String base = EndpointPublisher.baseUrl(EndpointPublisher.port());
        EndpointPublisher.publishHello(base);
        EndpointPublisher.publishSecureHello(base, EndpointPublisher.USERS);
        System.out.println("WSDL        : " + base + "/hello?wsdl");
        System.out.println("Secure WSDL : " + base + "/hello-secure?wsdl");
        System.out.println("Serveur démarré. Arrêter avec le bouton Stop d'IntelliJ.");
    }
}
