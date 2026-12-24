package com.example.klog;

import android.content.Context;
import android.os.Build;
import java.io.File;
import java.util.concurrent.TimeUnit;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public final class Uploader {
    public static void run(Context c) {
        String token = Prefs.token(c), chat = Prefs.chat(c);
        if (token.isEmpty() || chat.isEmpty()) return;

        OkHttpClient client = new OkHttpClient.Builder()
                .callTimeout(90, TimeUnit.SECONDS).build();

        for (File f : LogStore.pending(c)) {
            try {
                RequestBody file = RequestBody.create(f, MediaType.parse("text/plain"));
                MultipartBody body = new MultipartBody.Builder().setType(MultipartBody.FORM)
                        .addFormDataPart("chat_id", chat)
                        .addFormDataPart("caption", Build.MANUFACTURER + " " + Build.MODEL)
                        .addFormDataPart("document", f.getName(), file)
                        .build();
                Request req = new Request.Builder()
                        .url("https://api.telegram.org/bot" + token + "/sendDocument")
                        .post(body).build();
                try (Response r = client.newCall(req).execute()) {
                    if (r.isSuccessful()) f.delete();
                }
            } catch (Exception ignored) { }
        }

        long cut = System.currentTimeMillis() - 3L * 86_400_000L;
        for (File f : LogStore.pending(c)) if (f.lastModified() < cut) f.delete();
    }
}