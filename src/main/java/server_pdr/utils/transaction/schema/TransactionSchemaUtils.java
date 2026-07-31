package server_pdr.utils.transaction.schema;

import server_pdr.transaction.schema.StringType;
import server_pdr.utils.pair.Pair;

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
            String value = values[i];

            if (i == values.length - 1) {//last without params
                value = value.split("\\?")[0];
            }

            if (!StringType.similar(value, schema.get(i).first(), schema.get(i).second())) {
                return false;
            }
        }

        return true;
    }

    public static HashMap<String, String> extractParams(String[] values, List<Pair<String, StringType>> schema) {
        HashMap<String, String> params = new HashMap<>();

        for (int i = 0; i < values.length; i++) {
            if (schema.get(i).second() == StringType.PARAM) {
                String value = values[i];

                if (i == values.length - 1) {//last without params
                    value = value.split("\\?")[0];
                }

                params.put(schema.get(i).first(), value);
            }
        }

        return params;
    }

    //footer?id=123&name=valera
    public static void supportParams(String lastValue, HashMap<String, String> paramsTable, HashMap<String, String> redirect) {
        String[] parts = lastValue.split("\\?");

        if (parts.length != 2) {
            return;
        }

        String paramsPart = parts[1];

        String[] raw_params = paramsPart.split("&");

        for (String raw_param : raw_params) {
            String[] param_values = raw_param.split("=", 2);

            if (param_values.length != 2) {
                continue; //incorrect params syntax
            }

            String name = param_values[0], value = param_values[1];

            String true_name = redirect.get(name);

            if (true_name == null) {
                continue; // unsupported param for end-point
            }

            paramsTable.put(true_name, value);
        }
    }
}