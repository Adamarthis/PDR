import server_pdr.transaction.schema.params.RedirectParam;
import server_pdr.transaction.schema.params.SingleParam;
import server_pdr.utils.pathParams.RedirectMapUtils;

public class RedirectMapGenerationTest {
    public static void main(String[] args) {
        System.out.println(RedirectMapUtils.parse(new SingleParam("name"), new RedirectParam("id", "client_id")));
    }
}
