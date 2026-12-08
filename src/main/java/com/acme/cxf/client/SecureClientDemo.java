package com.acme.cxf.client;

import com.acme.cxf.api.HelloService;
import jakarta.xml.ws.WebServiceException;

/**
 * Étape 10 — Client Java de l'endpoint sécurisé.
 * <p>
 * Montre les 3 cas : bon token, sans token, mauvais mot de passe.
 * Lancer {@code SecureServer} avant ce client.
 */
public class SecureClientDemo {

    private static final String ADDRESS = "http://localhost:8080/services/hello-secure";

    public static void main(String[] args) {
        // 1) Avec le bon UsernameToken -> succès
        HelloService ok = SecureClientFactory.create(ADDRESS, "student", "secret123");
        System.out.println("[AVEC TOKEN]        " + ok.sayHello("Hibatalah"));

        // 2) Sans token -> SOAP Fault
        HelloService noToken = SecureClientFactory.create(ADDRESS, null, null);
        try {
            noToken.sayHello("Hibatalah");
            System.out.println("[SANS TOKEN]        accepté (anormal !)");
        } catch (WebServiceException e) {
            System.out.println("[SANS TOKEN]        refusé -> " + e.getMessage());
        }

        // 3) Mauvais mot de passe -> SOAP Fault
        HelloService badPwd = SecureClientFactory.create(ADDRESS, "student", "mauvais");
        try {
            badPwd.sayHello("Hibatalah");
            System.out.println("[MAUVAIS MOT DE PASSE] accepté (anormal !)");
        } catch (WebServiceException e) {
            System.out.println("[MAUVAIS MOT DE PASSE] refusé -> " + e.getMessage());
        }
    }
}
