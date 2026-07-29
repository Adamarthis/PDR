import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import server_pdr.configs.DatabaseConfig;
import server_pdr.database.dao.AnswerDao;
import server_pdr.database.entity.Answer;

import java.util.Optional;

public class JdbcTest {
    public static void main(String[] args) {
        Jdbi jdbi = Jdbi.create(DatabaseConfig.getDbUrl(), DatabaseConfig.getDbUser(), DatabaseConfig.getDbPassword());
        jdbi.installPlugin(new SqlObjectPlugin());

        Optional<Answer> answer = jdbi.withExtension(AnswerDao.class, dao->dao.find_by_id(3));

        if (answer.isPresent()) {
            System.out.println(answer.get().getIsCorrect());
        }
    }
}
