# Usage Review

An in-memory Spring Boot API and standalone Angular dashboard for reviewing the supplied 30-day dataset across eight normalized services.

## Architecture & UX notes

- The source file is `backend/src/main/resources/service-usage.json`, copied from the provided `service-usage.json`. The repository groups case-insensitive service names and combines regional rows by service and date (summing requests, errors, and cost; taking the highest regional p95 latency). The supplied file includes missing service-days, null p95 latency, negative cost, and a service-name capitalization variant. `UsageSanitizer` forward-fills missing/null values (or starts at zero), caps requests at 2,000,000 and latency at 5,000 ms, clamps errors to requests and cost to $0–$10,000, derives error rate from sanitized counts, and marks adjusted rows with `anomaly: true`.
- `RateLimitInterceptor` allows 60 requests per client IP per rolling minute and returns an RFC 7807-shaped 429 response. `ApiExceptionHandler` maps invalid ranges to 400 and unexpected errors to a generic structured 500 response. Limits are in-memory and intended for this single-instance prototype.
- The UI uses a restrained slate and blue palette, compact information hierarchy, subtle hover and loading transitions, and responsive layouts. API failures stay in the data panel with retry; top-right error and rate-limit toasts auto-dismiss after five seconds. There are no blocking popups.

## Run

Requires Java 17+, Maven, Node.js, and npm. From the project root, run this single command to install frontend dependencies and start both applications:

```sh
npm install --prefix frontend && { (cd backend && mvn spring-boot:run) & (cd frontend && NG_CLI_ANALYTICS=false npm start) & wait; }
```

Then open [http://localhost:4200](http://localhost:4200) in your browser. The Angular dev server proxies `/api` requests to the Spring Boot API at http://localhost:8080. Both applications stop with Ctrl+C.

The API and dashboard default to the full available dataset range (October 1–30, 2026). The date picker is bounded to the dates present in the dataset and requests only records in the selected range. Optional API parameters are `from`, `to` (ISO date), and `service`; omitted dates default to the full available dataset range.

Run backend tests with `cd backend && mvn test`.
