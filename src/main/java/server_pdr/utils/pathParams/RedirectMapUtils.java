package server_pdr.utils.pathParams;

import server_pdr.transaction.schema.params.RedirectParam;

import java.util.HashMap;

public class RedirectMapUtils {
    public static HashMap<String, String> parse(RedirectParam... params) {
        HashMap<String, String> map = new HashMap<>();

        for (RedirectParam param : params) {
            map.put(param.getOutsideName(), param.getInsideName());
        }

        return map;
    }
}
