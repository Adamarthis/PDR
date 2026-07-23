package server_pdr.database.dao;

import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import server_pdr.database.entity.Answer;

import java.util.List;
import java.util.Optional;

@RegisterBeanMapper(Answer.class)
public interface AnswerDao {
    @SqlQuery("SELECT * FROM answer WHERE id = :id")
    Optional<Answer> find_by_id(@Bind("id") int id);

    @SqlQuery("SELECT * FROM answer WHERE qid = :question_id")
    List<Answer> find_by_question_id(@Bind("question_id") int question_id);

    @SqlQuery("SELECT * FROM answer")
    List<Answer> find_all();

    @SqlUpdate("INSERT INTO answer (qid, text, is_correct) VALUES (:question_id, :text, :is_correct)")
    @GetGeneratedKeys
    int insert(@Bind("question_id") int question_id, @Bind("text") String text, @Bind("is_correct") boolean is_correct);

    @SqlUpdate("UPDATE answer SET qid = :question_id, text = :text, is_correct = :is_correct WHERE id = :id")
    boolean update(@Bind("id") int id, @Bind("question_id") int question_id, @Bind("text") String text, @Bind("is_correct") boolean is_correct);

    @SqlUpdate("DELETE FROM answer WHERE id = :id")
    int delete_by_id(@Bind("id") int id);
}