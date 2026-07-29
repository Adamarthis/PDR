package server_pdr.database.dao;

import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import server_pdr.database.entity.Client;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@RegisterBeanMapper(Client.class)
public interface ClientDao {
    @SqlQuery("SELECT * FROM client WHERE id = :id")
    Optional<Client> find_by_id(@Bind("id") int id);

    @SqlQuery("SELECT * FROM client WHERE name = :name")
    Optional<Client> find_by_name(@Bind("name") String name);

    @SqlQuery("SELECT * FROM client WHERE email = :email")
    Optional<Client> find_by_email(@Bind("email") String email);

    @SqlQuery("SELECT * FROM client")
    List<Client> find_all();

    @SqlUpdate("INSERT INTO client (name, email, password, role) VALUES (:name, :email, :password, :role)")
    @GetGeneratedKeys
    long insert(@Bind("name") String name, @Bind("email") String email, @Bind("password") String password, @Bind("role") String role);

    @SqlUpdate("DELETE FROM client WHERE id = :id")
    int delete_by_id(@Bind("id") int id);
}