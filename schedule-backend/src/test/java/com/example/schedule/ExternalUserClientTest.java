package com.example.schedule;

import com.example.schedule.service.ExternalUserClient;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExternalUserClientTest {
    @Test
    void fetchesUserAccountFromExternalService() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse()
                    .setResponseCode(200)
                    .setHeader("Content-Type", "application/json")
                    .setBody("{\"id\":42,\"account\":\"alice\"}"));
            server.start();

            ExternalUserClient client = new ExternalUserClient(server.url("/").toString());

            String account = client.fetchAccount(42L);

            assertThat(account).isEqualTo("alice");
            assertThat(server.takeRequest().getPath()).isEqualTo("/users/42");
        }
    }
}
