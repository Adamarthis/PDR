package server_pdr.database.dao;

import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import server_pdr.database.entity.OAuthConfirmation;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@RegisterBeanMapper(OAuthConfirmation.class)
public interface OAuthConfirmationDao {
    @SqlQuery("SELECT * FROM oauth_confirmation WHERE state = :state")
    Optional<OAuthConfirmation> find_by_state(@Bind("state") String state);

    @SqlQuery("SELECT * FROM oauth_confirmation")
    List<OAuthConfirmation> find_all();

    @SqlUpdate("INSERT INTO oauth_confirmation (state, redirect_uri, expire_at) VALUES (:state, :redirect_uri, :expire_at)")
    void insert(@Bind("state") String state, @Bind("redirect_uri") String redirectUri, @Bind("expire_at") Instant expireAt);

    @SqlUpdate("DELETE FROM oauth_confirmation WHERE state = :state")
    int delete_by_state(@Bind("state") String state);
}