import server_pdr.utils.ConfigUtils;

public class ConfigResolveTest {
    public static void main(String[] args) {
        System.out.println(ConfigUtils.resolveField("1234df"));
        System.out.println(ConfigUtils.resolveField("${DB_PASSWORD}"));
        System.out.println(ConfigUtils.resolveField("${123}"));
        System.out.println(ConfigUtils.resolveField("${123:hello}"));
        System.out.println(ConfigUtils.resolveField("${123:hello:123}"));
    }
}
