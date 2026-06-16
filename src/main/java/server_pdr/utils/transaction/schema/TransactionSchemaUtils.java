package server_pdr.utils.transaction.schema;

import com.mysql.cj.conf.ConnectionUrlParser.Pair;
import server_pdr.transaction.schema.StringType;
import server_pdr.transaction.schema.TransactionSchema;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class TransactionSchemaUtils {
    public static String[] separate(String path, String sep) {
        //Разделяет строку через sep и удаляет пустые элементы из массива
        return Arrays.stream(path.split(sep)).filter(str -> !str.isBlank()).toArray(String[]::new);
    }

    public static List<Pair<String, StringType>> parse(String path, String sep) {
        String[] values = separate(path, sep);

        List<Pair<String, StringType>> schema = new ArrayList<>();

        for (String param : values) {
            StringBuilder builder = new StringBuilder(param);
            StringType type = StringType.get(builder);

            schema.add(new Pair<>(builder.toString(), type));
        }

        return schema;
    }

    public static boolean similar(String[] values, List<Pair<String, StringType>> schema) {
        if (values.length != schema.size()) {
            return false;
        }

        for (int i = 0; i < values.length; i++) {
            if (!StringType.similar(values[i], schema.get(i).left, schema.get(i).right)) {
                return false;
            }
        }

        return true;
    }

    public static HashMap<String, String> extractParams(String[] values, List<Pair<String, StringType>> schema) {
        HashMap<String, String> params = new HashMap<>();

        for (int i = 0; i < values.length; i++) {
            if (schema.get(i).right == StringType.PARAM) {
                params.put(schema.get(i).left, values[i]);
            }
        }

        return params;
    }
}