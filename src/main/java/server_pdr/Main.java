package server_pdr;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import server_pdr.dao.AnswerDao;
import server_pdr.dao.QuestionDao;
import server_pdr.dao.ThemeDao;
import server_pdr.entity.Question;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        String database_name = "database_pdr";
        Jdbi jdbi = Jdbi.create("jdbc:mysql://localhost:3306/" + database_name, "root", "15042008");
        jdbi.installPlugin(new SqlObjectPlugin());

        //jdbi.useExtension(ThemeDao.class, dao -> dao.insert("new theme"));
        //jdbi.useExtension(QuestionDao.class, dao -> dao.insert(1, "майн или бравл?", "image/image01.png"));
        //jdbi.useExtension(AnswerDao.class, dao -> dao.insert(1, "майн", true));
        //jdbi.useExtension(AnswerDao.class, dao -> dao.insert(1, "бравл", false));
        //jdbi.useExtension(QuestionDao.class, dao -> dao.insert(1, "бравл или роблокс?", "image/image02.png"));
        //jdbi.useExtension(AnswerDao.class, dao -> dao.insert(2, "бравл", false));
        //jdbi.useExtension(AnswerDao.class, dao -> dao.insert(2, "роблокс", true));

        List<Question> questions = jdbi.withExtension(QuestionDao.class, dao->dao.get_by_theme_id(1));
    }
}
