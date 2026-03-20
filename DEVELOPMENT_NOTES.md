# DEVELOPMENT_NOTES.md

## Overall Approach
Layered Spring Boot REST service with Controller, Service, Domain, and Repository layers.
Evaluation flow: validate input → check eligibility → generate offer → persist → return response.

## Key Design Decisions
- Split business logic into focused single-responsibility services:
  - RiskClassificationService: credit score to risk band
  - InterestRateService: computes final rate from premiums
  - EmiCalculatorService: BigDecimal EMI formula
  - EligibilityService: applies all 3 rejection rules
  - LoanApplicationService: orchestrates the full flow
- Two EMI thresholds: 60% eligibility gate and 50% offer gate
- BigDecimal with scale=2 and HALF_UP rounding throughout
- H2 in-memory database for audit storage

## Trade-offs Considered
- H2 in-memory DB: zero setup but data lost on restart
- Manual mapping instead of MapStruct: simpler and explicit

## Assumptions Made
- Tenure boundary: age + tenureMonths/12 <= 65 (fractional years allowed)
- Loan size premium applies only when amount strictly greater than 10,00,000
- riskBand is null in rejected responses as per spec

## Improvements With More Time
- Replace H2 with PostgreSQL
- Add GET /applications/{id} endpoint
- Add OpenAPI/Swagger documentation
- Add structured logging with correlation IDs
- Add Docker support
