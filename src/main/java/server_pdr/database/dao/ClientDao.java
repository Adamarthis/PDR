package server_pdr.database.dao;

import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import server_pdr.database.entity.Client;

import java.util.List;
import java.util.Optional;

@RegisterBeanMapper(Client.class)
public interface ClientDao {
    @SqlQuery("SELECT * FROM client WHERE id = :id")
    Optional<Client> find_by_id(@Bind("id") int id);

    @SqlQuery("SELECT * FROM client WHERE name = :name")
    Optional<Client> find_by_name(@Bind("name") String name);

    @SqlQuery("SELECT * FROM client")
    List<Client> find_all();

    @SqlUpdate("INSERT INTO client (name, password) VALUES (:name, :password)")
    void insert(@Bind("name") String name, @Bind("password") String password);

    @SqlUpdate("DELETE FROM client WHERE id = :id")
    int delete_by_id(@Bind("id") int id);
}