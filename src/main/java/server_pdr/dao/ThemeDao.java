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
    Optional<Theme> get_by_id(@Bind("id") int id);

    @SqlUpdate("INSERT INTO theme (description) VALUES (:description)")
    void insert(@Bind("description") String description);

    @SqlUpdate("DELETE FROM theme WHERE id = :id")
    int delete_by_id(@Bind("id") int id);
}