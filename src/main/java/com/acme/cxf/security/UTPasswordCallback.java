package com.acme.cxf.security;

import org.apache.wss4j.common.ext.WSPasswordCallback;

import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.UnsupportedCallbackException;
import java.io.IOException;
import java.util.Map;

/**
 * Callback côté SERVEUR : WSS4J demande le mot de passe attendu pour
 * l'utilisateur reçu dans le UsernameToken, puis compare lui-même.
 * <p>
 * Si l'utilisateur est inconnu, aucun mot de passe n'est fourni :
 * WSS4J rejette alors la requête (SOAP Fault).
 */
public class UTPasswordCallback implements CallbackHandler {

    private final Map<String, String> users;

    public UTPasswordCallback(Map<String, String> users) {
        this.users = users;
    }

    @Override
    public void handle(Callback[] callbacks) throws IOException, UnsupportedCallbackException {
        for (Callback cb : callbacks) {
            if (cb instanceof WSPasswordCallback pc) {
                String pass = users.get(pc.getIdentifier());
                if (pass != null) {
                    pc.setPassword(pass);
                }
            }
        }
    }
}
