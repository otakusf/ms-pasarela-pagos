package ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WaitingConfirmationReviewResponse {
    private boolean dryRun;

    private int totalReviewed;
    private int totalApproved;
    private int totalRejected;
    private int totalNoAction;   // cuando PlaceToPay no devuelve cambio aplicable
    private int totalErrors;

    private List<WaitingConfirmationItemDto> items;
}
