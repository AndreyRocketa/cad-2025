package com.example.lab6;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.HeaderMap;
import retrofit2.http.POST;

interface TaskApi {
    @GET("api/csrf")
    Call<ApiClient.Csrf> csrf();

    @POST("api/session")
    Call<ApiClient.Account> openSession(@HeaderMap java.util.Map<String, String> headers);

    @GET("api")
    Call<List<Task>> tasks();
}
