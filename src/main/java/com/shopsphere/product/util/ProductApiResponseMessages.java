package com.shopsphere.product.util;

public final class ProductApiResponseMessages {

    private ProductApiResponseMessages() {
    }

    public static final int SUCCESS_CODE = 2000;
    public static final int CREATED_CODE = 2001;
    public static final int UPDATED_CODE = 2002;
    public static final int DELETED_CODE = 2003;
    public static final int NO_DATA_FOUND_CODE = 2004;

    public static final int CATEGORY_CREATED_CODE = 2300;
    public static final int CATEGORY_FETCHED_CODE = 2301;
    public static final int CATEGORY_LIST_FETCHED_CODE = 2302;
    public static final int CATEGORY_UPDATED_CODE = 2303;
    public static final int CATEGORY_STATUS_UPDATED_CODE = 2304;
    public static final int CATEGORY_DELETED_CODE = 2305;

    public static final int BRAND_CREATED_CODE = 2310;
    public static final int BRAND_FETCHED_CODE = 2311;
    public static final int BRAND_LIST_FETCHED_CODE = 2312;
    public static final int BRAND_UPDATED_CODE = 2313;
    public static final int BRAND_STATUS_UPDATED_CODE = 2314;
    public static final int BRAND_DELETED_CODE = 2315;

    public static final int PRODUCT_CREATED_CODE = 2320;
    public static final int PRODUCT_FETCHED_CODE = 2321;
    public static final int PRODUCT_LIST_FETCHED_CODE = 2322;
    public static final int PRODUCT_UPDATED_CODE = 2323;
    public static final int PRODUCT_STATUS_UPDATED_CODE = 2324;
    public static final int PRODUCT_DELETED_CODE = 2325;

    public static final int VARIANT_CREATED_CODE = 2330;
    public static final int VARIANT_FETCHED_CODE = 2331;
    public static final int VARIANT_LIST_FETCHED_CODE = 2332;
    public static final int VARIANT_UPDATED_CODE = 2333;
    public static final int VARIANT_DELETED_CODE = 2334;

    public static final int IMAGE_CREATED_CODE = 2340;
    public static final int IMAGE_FETCHED_CODE = 2341;
    public static final int IMAGE_LIST_FETCHED_CODE = 2342;
    public static final int IMAGE_UPDATED_CODE = 2343;
    public static final int IMAGE_DELETED_CODE = 2344;

    public static final int PRICE_CREATED_CODE = 2350;
    public static final int PRICE_FETCHED_CODE = 2351;
    public static final int PRICE_LIST_FETCHED_CODE = 2352;
    public static final int PRICE_UPDATED_CODE = 2353;

    public static final int ATTRIBUTE_CREATED_CODE = 2360;
    public static final int ATTRIBUTE_FETCHED_CODE = 2361;
    public static final int ATTRIBUTE_LIST_FETCHED_CODE = 2362;
    public static final int ATTRIBUTE_UPDATED_CODE = 2363;
    public static final int ATTRIBUTE_DELETED_CODE = 2364;

    public static final int ATTRIBUTE_VALUE_CREATED_CODE = 2370;
    public static final int ATTRIBUTE_VALUE_FETCHED_CODE = 2371;
    public static final int ATTRIBUTE_VALUE_LIST_FETCHED_CODE = 2372;
    public static final int ATTRIBUTE_VALUE_UPDATED_CODE = 2373;
    public static final int ATTRIBUTE_VALUE_DELETED_CODE = 2374;

    public static final int REVIEW_CREATED_CODE = 2380;
    public static final int REVIEW_FETCHED_CODE = 2381;
    public static final int REVIEW_LIST_FETCHED_CODE = 2382;
    public static final int REVIEW_UPDATED_CODE = 2383;
    public static final int REVIEW_STATUS_UPDATED_CODE = 2384;
    public static final int REVIEW_DELETED_CODE = 2385;

    public static final int STATUS_HISTORY_FETCHED_CODE = 2390;

    public static final int VALIDATION_ERROR_CODE = 4000;
    public static final int INVALID_REQUEST_CODE = 4001;
    public static final int RESOURCE_NOT_FOUND_CODE = 4100;
    public static final int DUPLICATE_RESOURCE_CODE = 4101;
    public static final int BUSINESS_ERROR_CODE = 4102;
    public static final int INVALID_STATUS_CODE = 4103;
    public static final int INTERNAL_SERVER_ERROR_CODE = 5000;

    public static final String VALIDATION_ERROR_MESSAGE = "Validation failed.";
    public static final String INVALID_REQUEST_MESSAGE = "Invalid request.";
    public static final String RESOURCE_NOT_FOUND_MESSAGE = "Requested resource not found.";
    public static final String DUPLICATE_RESOURCE_MESSAGE = "Resource already exists.";
    public static final String BUSINESS_ERROR_MESSAGE = "Business validation failed.";
    public static final String INTERNAL_SERVER_ERROR_MESSAGE = "Something went wrong. Please try again later.";
}