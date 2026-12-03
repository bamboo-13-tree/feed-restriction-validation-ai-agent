package kim.boot.ayfinal.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tools.jackson.databind.JsonNode;

@Getter
@Setter
@NoArgsConstructor
public class RestrictionRequest {

    private JsonNode restrictionReason;
}
