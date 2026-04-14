package com.example.recipeapp.data.api;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // Base URL de l’API Spoonacular
    private static final String BASE_URL = "https://api.spoonacular.com/";

    // Instance unique de Retrofit (singleton)
    private static Retrofit retrofit;

    public static Retrofit getClient() {
        if (retrofit == null) {

            // Intercepteur de log pour voir les requêtes/réponses dans Logcat (optionnel mais très utile)
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)  // si tu ne veux pas les logs, enlève cette ligne
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client) // client avec logs
                    .addConverterFactory(GsonConverterFactory.create()) // pour convertir JSON <-> objets Java
                    .build();
        }
        return retrofit;
    }
}