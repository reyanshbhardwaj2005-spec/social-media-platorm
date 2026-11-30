package com.photoshare.notification_serivce.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class DeviceTokenRequest {

    @NotBlank
    @Size(max = 4096)
    public String token;

    @NotBlank
    @Size(max = 20)
    public String platform;
}
