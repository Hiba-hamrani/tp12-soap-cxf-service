package com.acme.cxf.client;

import com.acme.cxf.api.HelloService;
import com.acme.cxf.model.Person;
import jakarta.xml.ws.Service;

import javax.xml.namespace.QName;
import java.net.URI;
import java.net.URL;

/**
 * Étape 8 — Client Java minimal (API standard JAX-WS).
 * <p>
 * Lancer {@code Server} (ou {@code SecureServer}) avant ce client.
 */
public class ClientDemo {

    public static void main(String[] args) throws Exception {
        URL wsdl = URI.create("http://localhost:8080/services/hello?wsdl").toURL();
        QName qname = new QName("http://api.cxf.acme.com/", "HelloService");

        Service svc = Service.create(wsdl, qname);
        HelloService port = svc.getPort(HelloService.class);

        System.out.println(port.sayHello("ClientJava"));

        Person p = port.findPersonById("P-777");
        System.out.println(p.getName());
        System.out.println(p);
    }
}
