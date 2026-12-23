package com.example.lab6;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.Credentials;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

final class ApiClient {
    private static final String BASE_URL = BuildConfig.BASE_URL;
    private final TaskApi api;
    private static Session currentSession;

    ApiClient(String username, String password) {
        String authorization = Credentials.basic(username, password, StandardCharsets.UTF_8);
        OkHttpClient http = new OkHttpClient.Builder()
                .followRedirects(false)
                .callTimeout(10, TimeUnit.SECONDS)
                .cookieJar(new CsrfCookieJar())
                .addInterceptor(chain -> chain.proceed(chain.request().newBuilder()
                        .header("Authorization", authorization)
                        .header("Accept", "application/json")
                        .build()))
                .build();
        api = new Retrofit.Builder().baseUrl(BASE_URL).client(http)
                .addConverterFactory(GsonConverterFactory.create()).build().create(TaskApi.class);
    }

    Session login() throws IOException {
        Csrf csrf = requireBody(api.csrf());
        if (csrf.headerName == null || csrf.token == null) {
            throw new IllegalStateException("Missing CSRF token");
        }
        Account account = requireBody(api.openSession(Collections.singletonMap(csrf.headerName, csrf.token)));
        if (account.username == null || account.role == null) {
            throw new IllegalStateException("Account details missing");
        }
        return new Session(this, account);
    }

    List<Task> listTasks() throws IOException {
        return requireBody(api.tasks());
    }

    static Session session() { return currentSession; }
    static void setSession(Session session) { currentSession = session; }

    private static <T> T requireBody(Call<T> call) throws IOException {
        Response<T> response = call.execute();
        if (!response.isSuccessful()) {
            try (ResponseBody ignored = response.errorBody()) {
                throw new HttpFailure(response.code());
            }
        }
        if (response.body() == null) {
            throw new IllegalStateException("Empty response");
        }
        return response.body();
    }

    static final class Csrf {
        String headerName;
        String token;
    }

    static final class Account {
        String username;
        String role;
    }

    static final class Session {
        final ApiClient api;
        final Account account;

        Session(ApiClient api, Account account) {
            this.api = api;
            this.account = account;
        }
    }

    static final class HttpFailure extends IOException {
        final int status;

        HttpFailure(int status) {
            this.status = status;
        }
    }

    private static final class CsrfCookieJar implements CookieJar {
        private Cookie csrf;

        @Override
        public synchronized void saveFromResponse(HttpUrl url, List<Cookie> cookies) {
            for (Cookie cookie : cookies) {
                if ("LAB5-XSRF-TOKEN".equals(cookie.name())) {
                    csrf = cookie.expiresAt() > System.currentTimeMillis() ? cookie : null;
                }
            }
        }

        @Override
        public synchronized List<Cookie> loadForRequest(HttpUrl url) {
            if (csrf != null && csrf.expiresAt() > System.currentTimeMillis() && csrf.matches(url)) {
                return Collections.singletonList(csrf);
            }
            return Collections.emptyList();
        }
    }
}

