package com.smoothresources.smoothdowndetector.core.pterodactyl;

import okhttp3.*;
import okio.BufferedSink;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;

public class PterodactylSender {

    public static void killServer(OkHttpClient client, String url, String pterodactylServerId, String apiKey) {
        executeAction(client, url, pterodactylServerId, apiKey, "kill");
    }

    public static void startServer(OkHttpClient client, String url, String pterodactylServerId, String apiKey) {
        executeAction(client, url, pterodactylServerId, apiKey, "start");
    }

    private static void executeAction(OkHttpClient client, String url, String serverId, String apiKey, String action) {
        Request request = new Request.Builder()
                .url(url.replace("%pteroServerId%", serverId))
                .header("Authorization", "Bearer " + apiKey)
                .post(new RequestBody() {
                    @Nullable
                    @Override
                    public MediaType contentType() {
                        return MediaType.parse("application/json; charset=utf-8");
                    }

                    @Override
                    public void writeTo(@NotNull BufferedSink bufferedSink) throws IOException {
                        bufferedSink.writeUtf8("{\"signal\":\"" + action + "\"}");
                    }
                })
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NotNull Call call, @NotNull IOException e) {
                System.out.println("Failed to send " + action + " to " + serverId);
                e.printStackTrace();
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                // Do nothing
            }
        });
    }
}
