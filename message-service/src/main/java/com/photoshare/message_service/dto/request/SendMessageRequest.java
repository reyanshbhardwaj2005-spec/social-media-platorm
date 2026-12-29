package com.photoshare.message_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SendMessageRequest {

    @NotBlank
    @Size(max = 200)
    private String content;

}
