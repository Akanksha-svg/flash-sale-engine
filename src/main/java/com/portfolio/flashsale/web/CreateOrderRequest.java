package com.portfolio.flashsale.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateOrderRequest(
        @NotNull UUID dropId,
        @NotBlank @Email String customerEmail,
        @Min(1) int quantity
) {}
