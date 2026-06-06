package com.example.numberbook;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

/**
 * Interface Retrofit décrivant les endpoints de l'API REST NumberBook.
 *
 * Retrofit génère automatiquement l'implémentation de cette interface
 * via RetrofitClient.getClient().create(ContactApi.class).
 */
public interface ContactApi {

    /**
     * Envoie un contact au backend pour insertion en base.
     * L'objet Contact est automatiquement sérialisé en JSON par Gson.
     * Endpoint : POST /api/insertContact.php
     */
    @POST("insertContact.php")
    Call<ApiResponse> insertContact(@Body Contact contact);

    /**
     * Récupère tous les contacts stockés dans la base distante.
     * Endpoint : GET /api/getAllContacts.php
     */
    @GET("getAllContacts.php")
    Call<List<Contact>> getAllContacts();

    /**
     * Recherche des contacts par nom ou numéro de téléphone.
     * Endpoint : GET /api/searchContact.php?keyword={keyword}
     */
    @GET("searchContact.php")
    Call<List<Contact>> searchContacts(@Query("keyword") String keyword);
}
