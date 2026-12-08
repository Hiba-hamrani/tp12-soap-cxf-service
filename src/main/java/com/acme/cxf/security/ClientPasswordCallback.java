package com.acme.cxf.security;

import org.apache.wss4j.common.ext.WSPasswordCallback;

import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;

/**
 * Callback côté CLIENT : fournit le mot de passe à placer
 * dans le UsernameToken du message SOAP sortant.
 */
public class ClientPasswordCallback implements CallbackHandler {

    private final String password;

    public ClientPasswordCallback(String password) {
        this.password = password;
    }

    @Override
    public void handle(Callback[] callbacks) {
        for (Callback cb : callbacks) {
            if (cb instanceof WSPasswordCallback pc) {
                pc.setPassword(password);
            }
        }
    }
}
