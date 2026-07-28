package com.mohnad.tareqstore;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;


public interface ApiService {


    @GET("products/category/{category}")
    Call<DummyProduct.DummyResponse> getProductsByCategory(@Path("category") String categoryName);
}
