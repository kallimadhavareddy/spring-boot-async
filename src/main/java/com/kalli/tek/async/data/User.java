package com.kalli.tek.async.data;

public record User( int id,
        String name,
        String username,
        String email,
        Address address,
        String phone,
        String website,
        Company company,
                    ErrorResponse errorResponse
) {


    // getters and setters
}
