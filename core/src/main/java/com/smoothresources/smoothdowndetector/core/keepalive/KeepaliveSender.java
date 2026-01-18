package com.smoothresources.smoothdowndetector.core.keepalive;

import okhttp3.*;
import okio.BufferedSink;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.logging.Logger;

public class KeepaliveSender {

    static boolean firstError = true;

    public static void sendKeepalive(OkHttpClient client, String url, String keepaliveServerId, @Nullable Logger logger) {
        Request request = new Request.Builder()
                .url(url)
                .post(new RequestBody() {
                    @Nullable
                    @Override
                    public MediaType contentType() {
                        return MediaType.parse("application/json; charset=utf-8");
                    }

                    @Override
                    public void writeTo(@NotNull BufferedSink bufferedSink) throws IOException {
                        bufferedSink.writeUtf8(keepaliveServerId);
                    }
                })
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NotNull Call call, @NotNull IOException e) {
                if (logger != null) {
                    logger.severe(e.getMessage());
                } else {
                    System.err.println(e.getMessage());
                }

                if (firstError) {
                    e.printStackTrace();
                    firstError = false;
                }
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                response.close(); // Close the response (to avoid resource leaks) and do nothing
            }
        });
    }
}
