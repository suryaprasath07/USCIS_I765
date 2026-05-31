package org.example.model;

import lombok.Data;
import org.example.model.enums.premiumInfoEnum;

@Data
public class PremiumInfoResponse {
    private premiumInfoEnum premiumInfoEnum;

    private String premiumDate;
}