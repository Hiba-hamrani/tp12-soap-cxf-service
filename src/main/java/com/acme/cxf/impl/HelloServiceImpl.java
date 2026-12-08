package com.acme.cxf.impl;

import com.acme.cxf.api.HelloService;
import com.acme.cxf.model.Person;
import jakarta.jws.WebService;

/**
 * Implémentation métier du service SOAP.
 * <p>
 * {@code serviceName} et {@code portName} donnent les noms des sections
 * {@code <service>} et {@code <port>} du WSDL.
 */
@WebService(
        serviceName = "HelloService",
        portName = "HelloServicePort",
        endpointInterface = "com.acme.cxf.api.HelloService",
        targetNamespace = "http://api.cxf.acme.com/"
)
public class HelloServiceImpl implements HelloService {

    @Override
    public String sayHello(String name) {
        return "Bonjour, " + (name == null || name.isBlank() ? "inconnu" : name);
    }

    @Override
    public Person findPersonById(String id) {
        // Maquette : pas de base de données dans ce TP
        return new Person(id, "Ada Lovelace", 36);
    }
}
