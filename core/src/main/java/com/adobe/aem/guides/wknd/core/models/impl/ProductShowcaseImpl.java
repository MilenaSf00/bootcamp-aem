package com.adobe.aem.guides.wknd.core.models.impl;

import com.adobe.aem.guides.wknd.core.models.ProductShowcase;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Model(adaptables = { SlingHttpServletRequest.class,
        Resource.class }, adapters = ProductShowcase.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class ProductShowcaseImpl implements ProductShowcase {

    private static final Logger LOG = LoggerFactory.getLogger(ProductShowcaseImpl.class);

    @ValueMapValue
    private String apiUrl;

    @ValueMapValue
    private String sectionTitle;

    @ValueMapValue
    private boolean showHighlightsOnly;

    private List<Product> products = new ArrayList<>();

    @PostConstruct
    protected void init() {
        if (apiUrl == null || apiUrl.isEmpty()) {
            LOG.warn("API URL não configurada para Product Showcase");
            return;
        }

        try {
            String jsonResponse = fetchFromApi(apiUrl);
            parseProducts(jsonResponse);
        } catch (Exception e) {
            LOG.error("Erro ao buscar produtos da API Commerce: {}", e.getMessage(), e);
        }
    }

    private String fetchFromApi(String apiUrl) throws Exception {
        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        StringBuilder response = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }
        return response.toString();
    }

    private void parseProducts(String jsonResponse) {
        Gson gson = new Gson();
        Type productListType = new TypeToken<ArrayList<ProductEntity>>() {
        }.getType();
        List<ProductEntity> allProducts = gson.fromJson(jsonResponse, productListType);

        if (allProducts != null) {
            if (showHighlightsOnly) {
                this.products = allProducts.stream()
                        .filter(ProductEntity::isHighlight)
                        .collect(Collectors.toList());
            } else {
                this.products = new ArrayList<>(allProducts);
            }
        }
    }

    @Override
    public String getSectionTitle() {
        return sectionTitle;
    }

    @Override
    public List<Product> getProducts() {
        return products;
    }

    @Override
    public boolean isEmpty() {
        return products == null || products.isEmpty();
    }

    /**
     * Classe interna para mapear o JSON da API do Adobe Commerce
     */
    private static class ProductEntity implements Product {
        private String sku;
        private String name;
        private double price;
        private String formattedPrice;
        private String type;
        private String description;
        private boolean highlight;
        private String techStack;
        private String imageUrl;

        @Override
        public String getSku() {
            return sku;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public double getPrice() {
            return price;
        }

        @Override
        public String getFormattedPrice() {
            return formattedPrice;
        }

        @Override
        public String getType() {
            return type;
        }

        @Override
        public String getDescription() {
            return description;
        }

        @Override
        public boolean isHighlight() {
            return highlight;
        }

        @Override
        public String getTechStack() {
            return techStack;
        }

        @Override
        public String getImageUrl() {
            return imageUrl;
        }
    }
}