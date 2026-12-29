package com.example.safeherai.data.network;

import com.example.safeherai.data.model.ImageMatch;
import com.example.safeherai.data.model.ProtectedImage;
import com.example.safeherai.data.model.VerifyResult;

import java.util.List;
import java.util.Map;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ApiService {

    // Auth
    @POST("api/v1/auth/register")
    Call<Map<String, Object>> register(@Body Map<String, String> body);

    @POST("api/v1/auth/login")
    Call<Map<String, Object>> login(@Body Map<String, String> body);

    @GET("api/v1/auth/me")
    Call<Map<String, Object>> getMe();

    // Image Protection
    @Multipart
    @POST("api/v1/images/protect")
    Call<ProtectedImage> protectImage(
            @Part MultipartBody.Part file,
            @Part("invisible_watermark") RequestBody invisibleWatermark,
            @Part("ownership_fingerprint") RequestBody ownershipFingerprint,
            @Part("remove_metadata") RequestBody removeMetadata,
            @Part("protection_strength") RequestBody protectionStrength
    );

    @GET("api/v1/images")
    Call<List<ProtectedImage>> listImages();

    @GET("api/v1/images/{protection_id}")
    Call<ProtectedImage> getImageDetails(
            @Path("protection_id") String protectionId
    );

    @POST("api/v1/images/{protection_id}/verify")
    Call<VerifyResult> verifyImage(
            @Path("protection_id") String protectionId
    );

    @DELETE("api/v1/images/{protection_id}")
    Call<Void> deleteImage(
            @Path("protection_id") String protectionId
    );

    // Monitoring & Matches
    @GET("api/v1/images/{protection_id}/matches")
    Call<List<ImageMatch>> getImageMatches(
            @Path("protection_id") String protectionId
    );

    @POST("api/v1/images/{protection_id}/scan")
    Call<Map<String, Object>> scanImageMatches(
            @Path("protection_id") String protectionId
    );

    // Safety / Emergency Contacts & Events
    @GET("api/v1/safety/contacts")
    Call<List<Map<String, Object>>> getContacts();

    @POST("api/v1/safety/contacts")
    Call<Map<String, Object>> addContact(@Body Map<String, Object> body);

    @DELETE("api/v1/safety/contacts/{contact_id}")
    Call<Void> deleteContact(@Path("contact_id") String contactId);

    @POST("api/v1/safety/events")
    Call<Map<String, Object>> triggerEmergencyEvent(@Body Map<String, Object> body);

    @GET("api/v1/safety/events")
    Call<List<Map<String, Object>>> getEmergencyEvents();

    @PATCH("api/v1/safety/events/{event_id}/resolve")
    Call<Map<String, Object>> resolveEmergencyEvent(@Path("event_id") String eventId);
}
