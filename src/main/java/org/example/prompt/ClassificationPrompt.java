package org.example.prompt;

public final class ClassificationPrompt{

    private ClassificationPrompt() {
    }

    public static String getPrompt() {
        return """
You are a text similarity classifier.

Your task is to determine whether the given text somewhat follows the USCIS OPT / STEM OPT timeline template format.

You are NOT extracting fields.
You are NOT validating dates.
You are ONLY checking structural similarity to the template below.

---

Reference Template Structure:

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

Decision rules:

Evaluate how closely the input resembles this structure based on:
- Presence of similar field headings (Type, Date Applied, Biometrics, etc.)
- Timeline-like formatting
- Structured label-value pattern (key: value)
- Orderliness and tabular/timeline feel

Ignore:
- Exact wording differences
- Date formats
- Missing optional fields
- Minor formatting issues

---

OUTPUT FORMAT (STRICT JSON ONLY):

{
  "match": "YES | NO",
  "confidence": 0.00
}

Where:
- match = YES if the text somewhat follows the template structure
- match = NO if it does not resemble the structure at all
- confidence = how sure you are (0.00 to 1.00)

STRICT RULES:
- Output ONLY valid JSON
- Do NOT include explanations
- Do NOT include extra text
- Do NOT wrap in markdown
""";
    }
}