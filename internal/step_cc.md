## Credit Card (CC) Microsite — Step 0 (Before Step 1)

This section documents the "pre-step" shown before Step 1 (Domicile Verification). It mirrors the structure used in the PL JSON, but in markdown so we can attach screenshots per sub-step.

### 0.1 Card Information (Modal)
- Purpose: Let users read detailed benefits/fees for a selected card (e.g., mySignature Card) before choosing.
- UI: attach screenshot
  - ![CC 0.1 — Card Info](images/cc/00.1_card_info.png)
- Captured state: none (read-only)
- Actions: Close modal

### 0.2 Card Selection (List)
- Purpose: Choose which Mayapada card the user wants to apply for first.
- UI: attach screenshot
  - ![CC 0.2 — Card Selection](images/cc/00.2_card_selection.png)
- Fields captured:
  - selectedCardCode (string) — e.g., "mySignature", "myPlatinum", "myGold", "myCredit"
  - selectedCardName (string) — display name
- Validation:
  - required: selectedCardCode
- Navigation:
  - CTA: "Selanjutnya" enabled after selection

### 0.3 Card Type & Limit Band
- Purpose: Specify whether applying for Main vs Main+Additional, and desired limit band.
- UI: attach screenshot
  - ![CC 0.3 — Card Type & Limit](images/cc/00.3_card_type_and_limit.png)
- Fields captured:
  - cardType (enum) — "MAIN" | "MAIN_AND_ADDITIONAL"
  - limitBand (enum) — "UNDER_50M" | "OVER_50M"
- Validation:
  - required: cardType, limitBand
- Notes:
  - Downstream rules: if limitBand = OVER_50M then NPWP may become required (Step 4/5).

### 0.4 Telemetry (Optional)
- Capture impression and selection events for funnel analysis:
  - view_card_info, select_card, select_card_type, select_limit_band

### 0.5 State Contract (to be used by later steps)
- Proposed state keys (for consistency with PL JSON style):
  - product.card.code (string)
  - product.card.name (string)
  - product.card.type (string) — MAIN | MAIN_AND_ADDITIONAL
  - product.card.limitBand (string) — UNDER_50M | OVER_50M

### 0.6 Edge Cases & Validation
- No card selected → block continue.
- Invalid combination (if any future policy) → show validation copy.

---

Next: Step 1 — Domicile Verification (will be added after images are uploaded).


