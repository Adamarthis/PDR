package server_pdr.transaction.check;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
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
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {

        return null;
    }
}
