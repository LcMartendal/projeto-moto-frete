package com.martendal.moto_frete_api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record   ApiResponseTokenDTO<T>(
        String message,
        T token
) {}
