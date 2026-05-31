package org.example.prompt;

public final class ExtractInfoPrompt{

    private ExtractInfoPrompt(){}

    public static String getPrompt() {
        return """
                You are a strict information extractor for USCIS OPT / STEM OPT timeline posts.
               
                You will be given text that may loosely follow a timeline format.
                
                Your job is to extract structured fields matching a Java entity.
                
                ---
                
                REFERENCE STRUCTURE (for understanding only):
                
                Type: Initial POST-COMPLETION OPT / STEM OPT EXTENSION
                Premium Processing: YES / NO
                Date Applied: MM/DD/YYYY
                Request for Initial Evidence (RFIE): MM/DD/YYYY (if applicable)
                Biometrics Requested: YES/NO | MM/DD/YYYY (if applicable)
                Biometrics Completed: MM/DD/YYYY
                Notice of Intent to Deny (NOID): YES/NO | MM/DD/YYYY (if applicable)
                Date Approved: MM/DD/YYYY
                Date Card Produced: MM/DD/YYYY
                Date Card Received: MM/DD/YYYY
                
                ---
                
                EXTRACTION RULES:
                
                1. applicationType
                - Extract if explicitly mentioned
                - Else: null
                
                2. Dates (ALL flat fields — DO NOT NEST)
                Extract only if explicitly present, else null:
                - appliedDate
                - rfe
                - biometricsRequested
                - biometricsCompleted
                - applicationApproved
                - applicationReceived
                
                3. applicationStatus RULES:
                
                - If text contains any of:
                  "denied", "rejected", "refused", "declined"
                  → "DECLINED"
                
                - Else if ANY of the following is NOT null:
                  applicationApproved OR applicationReceived
                  → "ACCEPTED"
                
                - Else
                  → "PROCESSING"
                
                5. IMPORTANT RULES:
                - Do NOT hallucinate missing values
                - Do NOT infer dates
                - Ignore formatting differences in dates
                - Treat input as noisy, partial, or semi-structured
                - Extract ONLY what is explicitly present and mentioned in above prompt
                
                ---
                
                OUTPUT FORMAT (STRICT JSON ONLY, FLAT FIELDS ONLY):
                
                {
                  "applicationType": "Initial POST-COMPLETION OPT / STEM OPT EXTENSION / null",
                  "appliedDate": null,
                  "rfe": null,
                  "biometricsRequested": null,
                  "biometricsCompleted": null,
                  "applicationApproved": null,
                  "applicationReceived": null,
                  "applicationStatus": "ACCEPTED / PROCESSING / DECLINED"
                }
               """;
    }
}
