package server_pdr.transaction.check;

import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;

import java.util.HashMap;

public class AccessLevelCheck implements Executable {
    private final String nameField, passwordField, roleField;

    public AccessLevelCheck(String nameField, String passwordField, String roleField) {
        this.nameField = nameField;
        this.passwordField = passwordField;
        this.roleField = roleField;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) {

        return null;
    }
}
