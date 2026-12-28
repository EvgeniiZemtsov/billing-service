package com.zemtsov.billing_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateSubscriberRequest(@NotBlank
                                      @Size(max = 255)
                                      String fullName,
                                      @NotBlank
                                      @Pattern(regexp = "^\\+?[1-9]\\d{6,14}$",
                                              message = "Некорректный формат телефона")
                                      String phone) {
}
