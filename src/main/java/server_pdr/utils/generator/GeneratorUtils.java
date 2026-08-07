package server_pdr.utils.generator;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.ClientDao;
import server_pdr.server.exceptions.UniqueNameGenerationException;

import java.security.SecureRandom;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class GeneratorUtils {
    public static String generateUUID() {
        return UUID.randomUUID().toString();
    }

    public static String generateConfirmCode() {
        SecureRandom random = new SecureRandom();
        int code = random.nextInt(1000000);
        return String.format("%06d", code);
    }

    public static String generateCode(String prefix, int size) {
        StringBuilder code = new StringBuilder(prefix.length() + size);
        code.append(prefix);

        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < size; i++) {
            code.append(random.nextInt(10));
        }

        return code.toString();
    }

    public static String generateUniqueName(String prefix, int size, Jdbi jdbi, int attempts) throws UniqueNameGenerationException {
        while (true) {
            final String name = generateCode(prefix, size);

            if (jdbi.withExtension(ClientDao.class, dao->dao.find_by_name(name)).isEmpty()) {
                return name;
            }

            attempts--;

            if (attempts <= 0) {
                throw new UniqueNameGenerationException("Unique name generation exception");
            }
        }
    }
}
