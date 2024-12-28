package org.entel.tcp_server.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class CreateDeviceDTO {
    @JsonProperty("imei")
    private String imei;
    @JsonProperty("password")
    private String password;
    @JsonProperty("id_consumer")
    private Long idConsumer;
}
