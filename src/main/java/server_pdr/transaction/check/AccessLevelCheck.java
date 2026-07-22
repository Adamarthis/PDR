package server_pdr.transaction.check;

import server_pdr.enums.Role;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.ErrorResponseUtils;

import java.util.HashMap;

public class AccessLevelCheck implements Executable {
    private final String roleField;
    private final Role requiredRole;

    public AccessLevelCheck(String roleField, Role requiredRole) {
        this.roleField = roleField;
        this.requiredRole = requiredRole;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String roleName = params.get(roleField);

        if (roleName == null) {
            return ErrorResponseUtils.createBadRequestResponse("Role name are not specified", responseFactory); //Роль не указана
        }

        Role role = Role.nameToRole(roleName);

        if (role == null) {
            return ErrorResponseUtils.createBadRequestResponse("Role is invalid", responseFactory); //Не существующая роль
        }

        if (role.getAccessLevel() < requiredRole.getAccessLevel()) {
            return ErrorResponseUtils.createAccessDeniedResponse("Access denied. To make it you must be '" + requiredRole.getName() + "', or higher", responseFactory); //access denied
        }

        return null;
    }
}