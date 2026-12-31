package com.yusuf.qa.api.data;

import io.restassured.http.Method;
import org.testng.annotations.DataProvider;

import java.util.Set;

public final class UnsupportedMethodData {
    private static final Set<String> COLLECTION_METHODS = Set.of("GET", "POST");
    private static final Set<String> PRODUCT_METHODS = Set.of("GET", "PUT", "DELETE");

    @DataProvider(name = "unsupportedMethods")
    public static Object[][] unsupportedMethods() {
        return new Object[][] {
                {Method.PUT, "/products", COLLECTION_METHODS},
                {Method.DELETE, "/products", COLLECTION_METHODS},
                {Method.PATCH, "/products", COLLECTION_METHODS},
                {Method.POST, "/products/1", PRODUCT_METHODS},
                {Method.PATCH, "/products/1", PRODUCT_METHODS}
        };
    }
}
