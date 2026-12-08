package com.acme.cxf;

import com.acme.cxf.api.HelloService;
import com.acme.cxf.client.SecureClientFactory;
import com.acme.cxf.model.Person;
import jakarta.xml.ws.Service;
import jakarta.xml.ws.WebServiceException;
import org.apache.cxf.endpoint.Server;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.xml.namespace.QName;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'intégration : démarre les deux endpoints sur un port dédié (9091)
 * pour ne pas entrer en conflit avec un serveur lancé à la main sur 8080.
 */
class HelloServiceIntegrationTest {

    private static final String BASE = EndpointPublisher.baseUrl(9091);
    private static final String HELLO = BASE + "/hello";
    private static final String HELLO_SECURE = BASE + "/hello-secure";

    private static Server helloServer;
    private static Server secureServer;

    @BeforeAll
    static void startServers() {
        helloServer = EndpointPublisher.publishHello(BASE);
        secureServer = EndpointPublisher.publishSecureHello(BASE, EndpointPublisher.USERS);
    }

    @AfterAll
    static void stopServers() {
        if (secureServer != null) secureServer.destroy();
        if (helloServer != null) helloServer.destroy();
    }

    private static HelloService publicClient() {
        JaxWsProxyFactoryBean factory = new JaxWsProxyFactoryBean();
        factory.setServiceClass(HelloService.class);
        factory.setAddress(HELLO);
        return (HelloService) factory.create();
    }

    @Test
    @DisplayName("Le WSDL est accessible et décrit les 2 opérations + le type Person")
    void wsdlIsAvailable() throws Exception {
        String wsdl;
        try (InputStream in = URI.create(HELLO + "?wsdl").toURL().openStream()) {
            wsdl = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        assertTrue(wsdl.contains("wsdl:definitions"));
        assertTrue(wsdl.contains("SayHello"));
        assertTrue(wsdl.contains("FindPerson"));
        assertTrue(wsdl.contains("person"));
        assertTrue(wsdl.contains("HelloServicePort"));
    }

    @Test
    @DisplayName("SayHello renvoie une salutation personnalisée")
    void sayHello() {
        assertEquals("Bonjour, Hibatalah", publicClient().sayHello("Hibatalah"));
    }

    @Test
    @DisplayName("SayHello sans nom renvoie 'inconnu'")
    void sayHelloWithoutName() {
        assertEquals("Bonjour, inconnu", publicClient().sayHello(""));
    }

    @Test
    @DisplayName("FindPerson renvoie un objet Person désérialisé par JAXB")
    void findPerson() {
        Person p = publicClient().findPersonById("P-777");
        assertEquals("P-777", p.getId());
        assertEquals("Ada Lovelace", p.getName());
        assertEquals(36, p.getAge());
    }

    @Test
    @DisplayName("Le client JAX-WS standard (Service.create + QName) fonctionne")
    void standardJaxWsClient() throws Exception {
        Service svc = Service.create(URI.create(HELLO + "?wsdl").toURL(),
                new QName("http://api.cxf.acme.com/", "HelloService"));
        HelloService port = svc.getPort(HelloService.class);
        assertEquals("Bonjour, ClientJava", port.sayHello("ClientJava"));
    }

    @Test
    @DisplayName("Endpoint sécurisé : succès avec student/secret123")
    void secureWithValidToken() {
        HelloService client = SecureClientFactory.create(HELLO_SECURE, "student", "secret123");
        assertEquals("Bonjour, Hibatalah", client.sayHello("Hibatalah"));
        assertEquals("Ada Lovelace", client.findPersonById("P-1").getName());
    }

    @Test
    @DisplayName("Endpoint sécurisé : refus sans token (SOAP Fault)")
    void secureWithoutToken() {
        HelloService client = SecureClientFactory.create(HELLO_SECURE, null, null);
        assertThrows(WebServiceException.class, () -> client.sayHello("Hibatalah"));
    }

    @Test
    @DisplayName("Endpoint sécurisé : refus avec un mauvais mot de passe")
    void secureWithWrongPassword() {
        HelloService client = SecureClientFactory.create(HELLO_SECURE, "student", "mauvais");
        assertThrows(WebServiceException.class, () -> client.sayHello("Hibatalah"));
    }

    @Test
    @DisplayName("Endpoint sécurisé : refus avec un utilisateur inconnu")
    void secureWithUnknownUser() {
        HelloService client = SecureClientFactory.create(HELLO_SECURE, "pirate", "secret123");
        assertThrows(WebServiceException.class, () -> client.sayHello("Hibatalah"));
    }
}
