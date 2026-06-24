package server_pdr.database.dao;

import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import server_pdr.database.entity.Session;
import server_pdr.database.entity.Theme;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@RegisterBeanMapper(Session.class)
public interface SessionDao {
    @SqlQuery("SELECT * FROM session WHERE session_key = :session_key")
    Optional<Session> find_by_session_key(@Bind("session_key") String session_key);

    @SqlUpdate("INSERT INTO session (session_key, client_id, role, issued_at, expire_at, revoked) VALUES (:session_key, :client_id, :role, :issued_at, :expire_at, :revoked)")
    void insert(@Bind("session_key") String session_key, @Bind("client_id") long client_id, @Bind("role") String role, @Bind("issued_at") Instant issued_at, @Bind("expire_at") Instant expire_at, @Bind("revoked") boolean revoked);
}