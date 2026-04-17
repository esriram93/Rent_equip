package com.example.rentequip;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // Use 10.0.2.2 if you are using an Android Emulator
    // Use 192.168.137.1 if you are using a physical device connected to your PC
    private static final String BASE_URL = "http://192.168.137.1/equip_rental_api/api/";

    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}
