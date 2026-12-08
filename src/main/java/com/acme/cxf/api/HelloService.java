package com.acme.cxf.api;

import com.acme.cxf.model.Person;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

/**
 * Contrat JAX-WS du service (approche code-first).
 * <p>
 * CXF lit ces annotations pour générer le WSDL :
 * chaque méthode devient une opération ({@code SayHello}, {@code FindPerson}).
 */
@WebService(targetNamespace = "http://api.cxf.acme.com/")
public interface HelloService {

    /**
     * Renvoie une salutation personnalisée.
     *
     * @param name nom de la personne
     * @return "Bonjour, {name}"
     */
    @WebMethod(operationName = "SayHello")
    @WebResult(name = "greeting")
    String sayHello(@WebParam(name = "name") String name);

    /**
     * Recherche une personne par identifiant.
     *
     * @param id identifiant de la personne
     * @return la personne (objet sérialisé par JAXB)
     */
    @WebMethod(operationName = "FindPerson")
    @WebResult(name = "person")
    Person findPersonById(@WebParam(name = "id") String id);
}
