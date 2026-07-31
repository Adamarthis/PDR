package server_pdr.transaction.check.validation;

import server_pdr.enums.Role;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.ErrorResponseUtils;

import java.util.HashMap;

@Deprecated
public class RoleValidator implements Executable {
    private final String roleField;

    public RoleValidator(String roleField) {
        this.roleField = roleField;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final String role = params.get(roleField);

        if (Role.nameToRole(role) == null) {
            return ErrorResponseUtils.createBadRequestResponse("Role " + role + " is invalid", responseFactory);
        }

        return null;
    }
}
