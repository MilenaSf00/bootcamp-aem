package com.adobe.aem.guides.wknd.core.models;

import java.util.List;

public interface ProductShowcase {
    String getSectionTitle();
    List<Product> getProducts();
    boolean isEmpty();

    interface Product {
        String getSku();
        String getName();
        double getPrice();
        String getFormattedPrice();
        String getType();
        String getDescription();
        boolean isHighlight();
        String getTechStack();
        String getImageUrl();
    }
}