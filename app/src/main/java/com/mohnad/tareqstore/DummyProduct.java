package com.mohnad.tareqstore;

import java.util.List;


public class DummyProduct {
    public int id;
    public String title;
    public String description;
    public double price;
    public String thumbnail;
    public static class DummyResponse {
        public List<DummyProduct> products;
    }
}
