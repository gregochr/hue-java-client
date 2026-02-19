package gregochr.hue.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record HueResourceResponseDto(List<Object> errors, List<HueResourceDto> data) {
}
