package com.mohnad.tareqstore;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import android.widget.Toast;

public class ProductsActivity extends AppCompatActivity {

    private final ArrayList<Product> all = new ArrayList<>();
    private final ArrayList<Product> filtered = new ArrayList<>();
    private ProductAdapter adapter;
    private RecyclerView rvProducts;
    private TextView tvEmptyProducts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        MaterialToolbar topAppBar = findViewById(R.id.topAppBar);
        topAppBar.setNavigationOnClickListener(v -> finish());
        topAppBar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_cart) {
                startActivity(new Intent(this, CartActivity.class));
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                return true;
            }
            return false;
        });

        String categoryId = getIntent().getStringExtra("category_id");
        String categoryName = getIntent().getStringExtra("category_name");
        if (categoryName == null) categoryName = "Products";
        topAppBar.setTitle(categoryName);

        rvProducts = findViewById(R.id.rvProducts);
        tvEmptyProducts = findViewById(R.id.tvEmptyProducts);

        rvProducts.setLayoutManager(new LinearLayoutManager(this));

        // تهيئة الـ Adapter والـ RecyclerView بالبيانات الفارغة أولاً
        adapter = new ProductAdapter(filtered, product -> {
            Intent i = new Intent(ProductsActivity.this, DetailsActivity.class);
            i.putExtra("product", product);
            startActivity(i);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        rvProducts.setAdapter(adapter);

        // جلب البيانات من الـ API مباشرة
        loadProductsFromApi(categoryId);

        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override public void afterTextChanged(Editable s) {}
        });
    }

    // دالة جلب المنتجات من موقع DummyJSON باستخدام مكتبة Retrofit
    private void loadProductsFromApi(String categoryId) {
        // تحويل معرف الفئة المحلي إلى الاسم المطابق في سيرفر DummyJSON
        String apiCategory = "fragrances";
        if ("c1".equals(categoryId)) {
            apiCategory = "fragrances";
        } else if ("c2".equals(categoryId)) {
            apiCategory = "beauty";
        } else if ("c3".equals(categoryId)) {
            apiCategory = "skincare";
        } else if ("c4".equals(categoryId)) {
            apiCategory = "sunglasses";
        }

        // إظهار تنبيه بسيط للمستخدم يوضح بدء جلب المنتجات
        Toast.makeText(this, "Loading from API...", Toast.LENGTH_SHORT).show();

        // 1. تهيئة مكتبة Retrofit برابط موقع السيرفر الوهمي
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://dummyjson.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService apiService = retrofit.create(ApiService.class);

        // 2. إرسال الطلب بشكل غير متزامن (Asynchronous) لئلا تتجمد شاشة التطبيق
        apiService.getProductsByCategory(apiCategory).enqueue(new Callback<DummyProduct.DummyResponse>() {
            @Override
            public void onResponse(Call<DummyProduct.DummyResponse> call, Response<DummyProduct.DummyResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    all.clear();
                    
                    // تحويل كائنات السيرفر لـ Product وعرضها
                    for (DummyProduct dp : response.body().products) {
                        Product p = new Product(String.valueOf(dp.id), dp.title, dp.price, R.drawable.p1);
                        p.imageUrl = dp.thumbnail;
                        all.add(p);
                    }

                    filtered.clear();
                    filtered.addAll(all);

                    adapter.notifyDataSetChanged();
                    updateEmptyState();
                } else {
                    // في حال حدث خطأ بالسيرفر، نعود للمنتجات المحلية
                    Toast.makeText(ProductsActivity.this, "Server error, using local data", Toast.LENGTH_SHORT).show();
                    loadFallbackProducts(categoryId);
                }
            }

            @Override
            public void onFailure(Call<DummyProduct.DummyResponse> call, Throwable t) {
                // في حال انقطاع الإنترنت، ننتقل تلقائياً للمنتجات المخزنة محلياً
                Toast.makeText(ProductsActivity.this, "Offline: Loaded local products", Toast.LENGTH_SHORT).show();
                loadFallbackProducts(categoryId);
            }
        });
    }

    // دالة بديلة لتحميل البيانات محلياً من كود المشروع مباشرة
    private void loadFallbackProducts(String categoryId) {
        all.clear();
        List<Product> repoList = StoreRepository.getProducts(categoryId);
        if (repoList != null) all.addAll(repoList);

        filtered.clear();
        filtered.addAll(all);

        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void filter(String q) {
        filtered.clear();
        String x = q == null ? "" : q.toLowerCase().trim();

        if (x.isEmpty()) {
            filtered.addAll(all);
        } else {
            for (Product p : all) {
                if (p.name != null && p.name.toLowerCase().contains(x)) {
                    filtered.add(p);
                }
            }
        }

        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void updateEmptyState() {
        boolean isEmpty = filtered.isEmpty();
        tvEmptyProducts.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvProducts.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
}
