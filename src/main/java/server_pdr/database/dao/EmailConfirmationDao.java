package server_pdr.database.dao;

import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import server_pdr.database.entity.EmailConfirmation;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@RegisterBeanMapper(EmailConfirmation.class)
public interface EmailConfirmationDao {
    @SqlQuery("SELECT * FROM email_confirmation WHERE email = :email")
    Optional<EmailConfirmation> find_by_email(@Bind("email") String email);

    @SqlQuery("SELECT * FROM email_confirmation")
    List<EmailConfirmation> find_all();

    @SqlUpdate("INSERT INTO email_confirmation (email, name, password, code, retry_at, expire_at, attempts) VALUES (:email, :name, :password, :code, :retry_at, :expire_at, :attempts)")
    void insert(@Bind("email") String email, @Bind("name") String name, @Bind("password") String password, @Bind("code") String code, @Bind("retry_at") Instant retry_at, @Bind("expire_at") Instant expire_at, @Bind("attempts") int attempts);

    @SqlUpdate("UPDATE email_confirmation SET attempts = attempts - 1 WHERE email = :email")
    boolean decrease_attempts(@Bind("email") String email);

    @SqlUpdate("DELETE FROM email_confirmation WHERE email = :email")
    int delete_by_email(@Bind("email") String email);
}