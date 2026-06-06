import org.junit.jupiter.api.*;

import java.io.File;

public class testClient {
    Client instance = null;

    @BeforeAll
    static void first() {
        File userConfig = new File(Client.baseSettingsFileName);
        if (userConfig.exists()) {
            userConfig.renameTo(new File(Client.baseSettingsFileName + ".bak"));
        }
    }

    @AfterAll
    static void last() {
        File userConfig = new File(Client.baseSettingsFileName + ".bak");
        File testConfig = new File(Client.baseSettingsFileName);
        testConfig.delete();
        if (userConfig.exists()) {
            userConfig.renameTo(new File(Client.baseSettingsFileName));
        }
    }

    @BeforeEach
    void startUp() {
        instance = new Client("testy");
    }

    @Test
    @Disabled
    void given_whenGetIpOfServer_thenReturnServerIp() {
        String ip = instance.getIpOfServer();

        //Assertions.
    }

    @Test
    void givenUserName_whenGetName_thenReturnProperName() {
        String userName = "Test2";

        Client instance2 = new Client(userName);

        Assertions.assertEquals(userName, instance2.getUserName());
        Assertions.assertEquals("testy", instance.getUserName());
    }

    @Test
    void givenNoSettingsFile_whenDefaultClientConstructor_thenReturnDefaultConfig() {
        File configFile = new File(Client.baseSettingsFileName);
        String serverIp = instance.getIpOfServer();
        int serverPort = instance.getPortOfServer();

        Assertions.assertEquals("127.0.0.1", serverIp);
        Assertions.assertEquals(53720, serverPort);
    }


}
