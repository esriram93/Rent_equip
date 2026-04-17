package com.example.rentequip;

import com.google.gson.JsonObject;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    @POST("register.php")
    Call<JsonObject> registerUser(@Body JsonObject user);

    @POST("login.php")
    Call<JsonObject> loginUser(@Body JsonObject credentials);

    @GET("get_equipments.php")
    Call<List<Equipment>> getEquipments();

    @GET("my_orders.php")
    Call<List<Booking>> getMyOrders(@Query("user_id") int userId);

    @POST("book_equipment.php")
    Call<JsonObject> bookEquipment(@Body JsonObject bookingDetails);

    @POST("toggle_favorite.php")
    Call<JsonObject> toggleFavorite(@Body JsonObject favoriteDetails);

    @GET("get_profile.php")
    Call<JsonObject> getProfile(@Query("user_id") String userId);

    @GET("my_favorites.php")
    Call<JsonObject> getFavorites(@Query("user_id") String userId);

    @GET("user_notifications.php")
    Call<JsonObject> getNotifications(@Query("user_id") String userId);

    @POST("process_payment.php")
    Call<JsonObject> processPayment(@Body JsonObject paymentDetails);

    // Admin Endpoints
    @POST("admin_login.php")
    Call<JsonObject> adminLogin(@Body JsonObject credentials);
    @POST("signup.php")
    Call<JsonObject> signupUser(@Body JsonObject data);

    @GET("admin_get_enquiries.php")
    Call<List<Enquiry>> getEnquiries();

    @POST("admin_update_enquiry.php")
    Call<JsonObject> updateEnquiryStatus(@Body JsonObject enquiryUpdate);

}
