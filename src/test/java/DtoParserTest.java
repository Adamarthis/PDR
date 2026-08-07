import com.fasterxml.jackson.core.JsonProcessingException;
import server_pdr.database.dto.OAuthDto;
import server_pdr.utils.json.JsonUtils;

public class DtoParserTest {
    public static void main(String[] args) {
        String s = "{\n" +
                "  \"sub\": \"100610333004594756592\",\n" +
                "  \"picture\": \"https://lh3.googleusercontent.com/a-/ALV-UjVyo0VA39hhHRGnBSC2d6RglIFnjtQjJCBwUOYS5bBzIrYxbWY9\\u003ds96-c\",\n" +
                "  \"email\": \"plexa66@gmail.com\",\n" +
                "  \"email_verified\": false\n" +
                "}";

        try {
            OAuthDto dto = JsonUtils.fromJson(s, OAuthDto.class);

            System.out.println(dto.email() + " " + dto.email_verified() + " " + dto.sub());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
