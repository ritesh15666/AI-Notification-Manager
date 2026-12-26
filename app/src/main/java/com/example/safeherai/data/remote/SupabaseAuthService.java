package com.example.safeherai.data.remote;

import java.util.Map;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Query;

public interface SupabaseAuthService {

    @POST("auth/v1/signup")
    Call<Map<String, Object>> signUp(
            @Header("apikey") String apiKey,
            @Body Map<String, String> body
    );

    @POST("auth/v1/token")
    Call<Map<String, Object>> signIn(
            @Header("apikey") String apiKey,
            @Query("grant_type") String grantType,
            @Body Map<String, String> body
    );

    @POST("auth/v1/recover")
    Call<Void> recoverPassword(
            @Header("apikey") String apiKey,
            @Body Map<String, String> body
    );

    @POST("auth/v1/resend")
    Call<Void> resendConfirmation(
            @Header("apikey") String apiKey,
            @Body Map<String, String> body
    );

    @PUT("auth/v1/user")
    Call<Map<String, Object>> updateUser(
            @Header("apikey") String apiKey,
            @Header("Authorization") String token,
            @Body Map<String, String> body
    );
}
