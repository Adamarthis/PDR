package server_pdr.dao;

import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import server_pdr.entity.Answer;
import server_pdr.entity.Question;
import server_pdr.entity.Theme;

import java.util.List;
import java.util.Optional;

@RegisterBeanMapper(Theme.class)
public interface ThemeDao {
    @SqlQuery("SELECT * FROM theme WHERE id = :id")
    Optional<Theme> find_by_id(@Bind("id") int id);

    @SqlQuery("SELECT * FROM theme WHERE description = :description")
    Optional<Theme> find_by_description(@Bind("description") String description);

    @SqlQuery("SELECT * FROM theme WHERE description LIKE CONCAT('%', :sub, '%')")
    Optional<Theme> find_by_similar_description(@Bind("sub") String sub);

    @SqlQuery("SELECT * FROM theme")
    List<Theme> find_all();

    @SqlUpdate("INSERT INTO theme (description) VALUES (:description)")
    void insert(@Bind("description") String description);

    @SqlUpdate("DELETE FROM theme WHERE id = :id")
    int delete_by_id(@Bind("id") int id);
}