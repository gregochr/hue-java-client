package gregochr.hue.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record HueResourceReferenceDto(String rid, String rtype) {
}
