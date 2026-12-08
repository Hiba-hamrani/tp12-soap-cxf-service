package com.acme.cxf.client;

import com.acme.cxf.api.HelloService;
import com.acme.cxf.security.ClientPasswordCallback;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.ws.security.wss4j.WSS4JOutInterceptor;

import java.util.HashMap;
import java.util.Map;

/**
 * Fabrique de clients CXF pour l'endpoint sécurisé.
 * <p>
 * Avec un utilisateur : ajoute un UsernameToken dans le Header SOAP.
 * Sans utilisateur (null) : envoie la requête sans token (doit être refusée).
 */
public final class SecureClientFactory {

    private SecureClientFactory() {
    }

    public static HelloService create(String address, String user, String password) {
        JaxWsProxyFactoryBean factory = new JaxWsProxyFactoryBean();
        factory.setServiceClass(HelloService.class);
        factory.setAddress(address);

        if (user != null) {
            Map<String, Object> outProps = new HashMap<>();
            outProps.put("action", "UsernameToken");
            outProps.put("user", user);
            outProps.put("passwordType", "PasswordText");
            outProps.put("passwordCallbackRef", new ClientPasswordCallback(password));
            factory.getOutInterceptors().add(new WSS4JOutInterceptor(outProps));
        }
        return (HelloService) factory.create();
    }
}
