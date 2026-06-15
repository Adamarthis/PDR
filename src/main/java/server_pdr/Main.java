package server_pdr;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import server_pdr.config.ServerConfig;
import server_pdr.dao.QuestionDao;
import server_pdr.entity.Question;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        Jdbi jdbi = Jdbi.create(ServerConfig.getDbUrl(), ServerConfig.getDbUser(), ServerConfig.getDbPassword());
        jdbi.installPlugin(new SqlObjectPlugin());

        List<Question> questions = jdbi.withExtension(QuestionDao.class, dao->dao.find_all());

        for (Question question : questions) {
            System.out.println(question);
        }
    }
}
