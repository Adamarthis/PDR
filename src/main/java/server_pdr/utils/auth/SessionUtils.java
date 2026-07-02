package server_pdr.utils.auth;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.SessionDao;
import server_pdr.database.entity.Session;
import server_pdr.server.exceptions.InvalidSessionException;
import server_pdr.server.exceptions.SessionExpiredException;
import server_pdr.utils.generator.GeneratorUtils;

import java.time.Instant;
import java.util.Optional;

public class SessionUtils {
    public static String generate(Long id, String role, long expireDelay, Jdbi jdbi) {
        String key = GeneratorUtils.generateUUID();

        jdbi.useExtension(SessionDao.class, dao -> dao.insert(
                key,
                id,
                role,
                Instant.now(),
                Instant.now().plusSeconds(expireDelay),
                false)
        );

        return key;
    }

    public static Session get(String sessionKey, Jdbi jdbi) throws SessionExpiredException, InvalidSessionException {
        Optional<Session> raw_session = jdbi.withExtension(SessionDao.class, dao -> dao.find_by_session_key(sessionKey));

        if (raw_session.isPresent()) {
            Session session = raw_session.get();

            if (session.isValid()) {
                return session;
            }
            else {
                throw new SessionExpiredException("Session key is expired");
            }
        }
        else {
            throw new InvalidSessionException("Session key is invalid");
        }
    }
}
