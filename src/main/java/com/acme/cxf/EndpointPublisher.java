package com.acme.cxf;

import com.acme.cxf.impl.HelloServiceImpl;
import com.acme.cxf.security.UTPasswordCallback;
import org.apache.cxf.ext.logging.LoggingFeature;
import org.apache.cxf.jaxws.JaxWsServerFactoryBean;
import org.apache.cxf.ws.security.wss4j.WSS4JInInterceptor;

import java.util.HashMap;
import java.util.Map;

/**
 * Regroupe la publication des endpoints CXF, pour la réutiliser dans
 * {@link Server}, {@link SecureServer} et les tests d'intégration.
 */
public final class EndpointPublisher {

    /** Port par défaut (modifiable avec -Dsoap.port=9090 si 8080 est occupé). */
    public static final int DEFAULT_PORT = 8080;

    /** Utilisateurs autorisés sur l'endpoint sécurisé (démo uniquement). */
    public static final Map<String, String> USERS = Map.of("student", "secret123");

    private EndpointPublisher() {
    }

    public static int port() {
        return Integer.getInteger("soap.port", DEFAULT_PORT);
    }

    public static String baseUrl(int port) {
        return "http://localhost:" + port + "/services";
    }

    /** Publie l'endpoint public : {base}/hello */
    public static org.apache.cxf.endpoint.Server publishHello(String baseUrl) {
        JaxWsServerFactoryBean factory = new JaxWsServerFactoryBean();
        factory.setServiceClass(HelloServiceImpl.class);
        factory.setServiceBean(new HelloServiceImpl());
        factory.setAddress(baseUrl + "/hello");
        factory.getFeatures().add(loggingFeature());
        return factory.create();
    }

    /** Publie l'endpoint protégé par WS-Security UsernameToken : {base}/hello-secure */
    public static org.apache.cxf.endpoint.Server publishSecureHello(String baseUrl, Map<String, String> users) {
        Map<String, Object> inProps = new HashMap<>();
        inProps.put("action", "UsernameToken");
        inProps.put("passwordType", "PasswordText");
        inProps.put("passwordCallbackRef", new UTPasswordCallback(users));

        WSS4JInInterceptor wssIn = new WSS4JInInterceptor(inProps);

        JaxWsServerFactoryBean factory = new JaxWsServerFactoryBean();
        factory.setServiceClass(HelloServiceImpl.class);
        factory.setServiceBean(new HelloServiceImpl());
        factory.setAddress(baseUrl + "/hello-secure");
        factory.getFeatures().add(loggingFeature());

        org.apache.cxf.endpoint.Server server = factory.create();
        server.getEndpoint().getInInterceptors().add(wssIn);
        return server;
    }

    /** Affiche les messages SOAP entrants/sortants dans la console. */
    private static LoggingFeature loggingFeature() {
        LoggingFeature feature = new LoggingFeature();
        feature.setPrettyLogging(true);
        return feature;
    }
}
