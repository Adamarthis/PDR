package server_pdr.database.dao;

import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import server_pdr.database.entity.Question;

import java.util.List;
import java.util.Optional;

@RegisterBeanMapper(Question.class)
public interface QuestionDao {
    @SqlQuery("SELECT * FROM question WHERE id = :id")
    Optional<Question> find_by_id(@Bind("id") int id);

    @SqlQuery("SELECT * FROM question WHERE tid = :theme_id")
    List<Question> find_by_theme_id(@Bind("theme_id") int theme_id);

    @SqlQuery("SELECT * FROM question")
    List<Question> find_all();

    @SqlUpdate("INSERT INTO question (tid, description, image_path) VALUES (:theme_id, :description, :image_path)")
    @GetGeneratedKeys
    int insert(@Bind("theme_id") int theme_id, @Bind("description") String description, @Bind("image_path") String image_path);

    @SqlUpdate("UPDATE question SET tid = :theme_id, description = :description, image_path = :image_path WHERE id = :id")
    boolean update(@Bind("id") int id, @Bind("theme_id") int theme_id, @Bind("description") String description, @Bind("image_path") String image_path);

    @SqlUpdate("DELETE FROM question WHERE id = :id")
    int delete_by_id(@Bind("id") int id);
}