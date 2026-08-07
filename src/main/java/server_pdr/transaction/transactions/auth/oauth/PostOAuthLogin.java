package server_pdr.transaction.transactions.auth.oauth;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.builder.api.DefaultApi20;
import com.github.scribejava.core.exceptions.OAuthException;
import com.github.scribejava.core.model.*;
import com.github.scribejava.core.oauth.OAuth20Service;
import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.ClientDao;
import server_pdr.database.dao.OAuthConfirmationDao;
import server_pdr.database.dto.OAuthDto;
import server_pdr.database.dto.SessionKeyDto;
import server_pdr.database.entity.Client;
import server_pdr.database.entity.OAuthConfirmation;
import server_pdr.enums.Role;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.server.exceptions.UniqueNameGenerationException;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.RequiredBodyParamsCheck;
import server_pdr.utils.auth.EmailUtils;
import server_pdr.utils.auth.SessionUtils;
import server_pdr.utils.generator.GeneratorUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.ErrorResponseUtils;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

public class PostOAuthLogin extends AbstractTransaction {
    private final ServiceBuilder builder;
    private final DefaultApi20 api;
    private final String apiUrl;

    private final long expireDelay;

    private final String role;

    private String codeField, stateField;
    private Jdbi jdbi;

    public PostOAuthLogin(ServiceBuilder builder, DefaultApi20 api, String apiUrl, long expireDelay, Role role, String codeField, String stateField, Jdbi jdbi) {
        this.builder = builder;
        this.api = api;
        this.apiUrl = apiUrl;
        this.expireDelay = expireDelay;
        this.role = role.getName();
        this.codeField = codeField;
        this.stateField = stateField;

        this.jdbi = jdbi;

        super.addCheck(new RequiredBodyParamsCheck(new String[]{codeField, stateField}));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final String code = params.get(codeField);
        final String state = params.get(stateField);

        Optional<OAuthConfirmation> raw_confirmation = jdbi.withExtension(OAuthConfirmationDao.class, dao->dao.find_by_state(state));

        if (raw_confirmation.isEmpty()) {
            return ErrorResponseUtils.createBadRequestResponse("state is incorrect", responseFactory); //Нет такого state
        }

        OAuthConfirmation confirmation = raw_confirmation.get();

        if (confirmation.isExpired()) {
            jdbi.useExtension(OAuthConfirmationDao.class, dao->dao.delete_by_state(state)); //expire remove

            return ErrorResponseUtils.createBadRequestResponse("confirmation is expired", responseFactory); //Просрочен
        }

        OAuth20Service service = builder
                .callback(confirmation.getRedirectUri())
                .build(api);

        try {
            OAuth2AccessToken accessToken = service.getAccessToken(new Verifier(code));

            OAuthRequest oAuthRequest = new OAuthRequest(Verb.GET, apiUrl, service);
            service.signRequest(accessToken, oAuthRequest);
            Response response = oAuthRequest.send();

            if (!response.isSuccessful()) {
                return ErrorResponseUtils.createBadRequestResponse(response.getBody(), responseFactory);
            }

            String body = response.getBody();

            //Получены данные от google
            OAuthDto oAuthDto = JsonUtils.fromJson(body, OAuthDto.class);

            String email = oAuthDto.email();

            Optional<Client> raw_client = jdbi.withExtension(ClientDao.class, dao->dao.find_by_email(email));

            //Такой юзер уже есть
            if (raw_client.isPresent()) {
                Client client = raw_client.get();

                String sessionKey = SessionUtils.generate((long)client.getId(), client.getRole(), expireDelay, jdbi);

                return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(new SessionKeyDto(sessionKey)), ContentType.JSON, responseFactory);
            }

            String name = GeneratorUtils.generateUniqueName(EmailUtils.extractName(email) + "_", 8, jdbi, 5);

            long id = jdbi.withExtension(ClientDao.class, dao -> dao.insert(name, email, "", role));

            String sessionKey = SessionUtils.generate(id, role, expireDelay, jdbi);

            jdbi.useExtension(OAuthConfirmationDao.class, dao->dao.delete_by_state(state)); //success remove
            return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(new SessionKeyDto(sessionKey)), ContentType.JSON, responseFactory);
        } catch (OAuthException e) {
            return ErrorResponseUtils.createBadRequestResponse("OAuth exception: " + e.getLocalizedMessage(), responseFactory);
        } catch (JsonProcessingException e) {
            return ErrorResponseUtils.createInternalServerError("Json exception: " + e.getLocalizedMessage(), responseFactory);
        } catch (IOException | InterruptedException | ExecutionException e) {
            return ErrorResponseUtils.createBadRequestResponse("I/O exception: " + e.getLocalizedMessage(), responseFactory);
        } catch (UniqueNameGenerationException e) {
            return ErrorResponseUtils.createInternalServerError("Unknown error of name generation. Lost all attempts", responseFactory);
        }
    }
}
