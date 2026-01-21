package com.kalli.tek.async.data;

import lombok.Data;


public record Address (
     String street,
     String suite,
     String city,
     String zipcode,
     Geo geo){
    // getters and setters
}

