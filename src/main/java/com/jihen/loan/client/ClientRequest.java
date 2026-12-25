package com.jihen.loan.client;

import jakarta.validation.constraints.NotBlank;

public record ClientRequest(@NotBlank String name) {
}