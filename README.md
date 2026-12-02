# Team 15 - Carbon Footprint Tracking and Sustainability Analytics Platform

Enterprise Java 17 & Spring Boot 3.x web application for tracking, analyzing, and reducing organizational carbon emissions across business units, paired with a responsive Bootstrap 5 + Chart.js dashboard and full CI/CD DevOps pipeline configuration (Jenkins + SonarQube + JFrog Artifactory).

## Project Aim
Enable organizations to monitor electricity, fuel, transportation, and operational carbon emissions per department, automatically compute CO2e (`kg` and metric tons) using configurable emission factors, flag high-emission activities, analyze Month-over-Month (MoM) and Year-over-Year (YoY) trends, and generate rule-based sustainability recommendations.

## Tech Stack
- **Backend:** Java 17, Spring Boot 3.3.5 (Spring Web, Spring Data JPA, Jakarta Validation)
- **Database:** H2 In-Memory Database (pre-seeded on startup via `DataSeeder`)
- **Frontend:** HTML5, Bootstrap 5.3, Bootstrap Icons, Chart.js 4.4 (`src/main/resources/static/index.html`)
- **Testing & Coverage:** JUnit 5, Mockito, Spring MockMvc, JaCoCo (`0.8.12`)
- **CI/CD & DevOps:** Maven, Jenkins (`Jenkinsfile`), SonarQube (`sonar-project.properties`), JFrog Artifactory

## Implemented Modules
1. **Organization & Business Units:** CRUD APIs for organizations and departments with monthly CO2e budgets.
2. **Electricity & Fuel Consumption:** Log kWh electricity and diesel/petrol/natural gas liters per business unit.
3. **Transportation & Operational Activities:** Log distance (km), vehicle type, and operational hours.
4. **Configurable Emission Factors & Calculation Engine:** Editable factors and high-emission thresholds stored in H2 with optional historical recalculation.
5. **Department-Wise Reports:** Aggregated emissions by business unit and source category with budget utilization.
6. **Monthly vs. Annual Comparison:** 12-month rolling MoM and YoY trend analysis.
7. **High-Emission Identification:** Automatic `HIGH EMISSION` flagging when calculated CO2e exceeds configurable thresholds.
8. **Rule-Based Recommendations:** Tailored reduction strategies based on each department's dominant emission source.
9. **Sustainability Dashboard:** Interactive KPI cards, stacked bar chart, YoY line chart, category doughnut chart, and filterable activity ledger.
10. **Exportable Reports:** One-click CSV report download (`/api/reports/export/csv`) and print-friendly layout.

## How to Run Locally

```bash
# 1. Run unit and integration tests + generate JaCoCo coverage report
mvn clean test jacoco:report

# 2. Start the Spring Boot application
mvn spring-boot:run
```

Open your browser at:
- **Dashboard UI:** `http://localhost:8080/`
- **H2 Database Console:** `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:carbondb`, Username: `sa`, Password: *(blank)*)

## Key REST API Endpoints
- `GET /api/reports/dashboard` — KPI summary, department reports, MoM/YoY trends, recommendations
- `GET /api/reports/departments` — Department-wise emission totals
- `GET /api/reports/trends` — Monthly & annual comparisons
- `GET /api/reports/recommendations` — Rule-based reduction recommendations
- `GET /api/reports/export/csv` — Download sustainability performance CSV report
- `GET/POST/PUT/DELETE /api/organizations` & `/api/business-units` — Organization & department CRUD
- `GET /api/activities`, `POST /api/activities/energy`, `POST /api/activities/transport`, `DELETE /api/activities/{id}`
- `GET /api/emission-factors`, `PUT /api/emission-factors/{id}`

## DevOps Pipeline Setup (Jenkins + SonarQube + Artifactory)
1. **Jenkins (`Jenkinsfile`):** Configure tools `JDK17` and `Maven3`, SonarQube server `SonarQubeServer`, and Artifactory server `artifactory-server`.
2. **Pipeline Stages:** `Checkout from Git` → `Build & Unit Test` (`mvn clean test jacoco:report`) → `SonarQube Analysis` (`mvn sonar:sonar`) → `Package Application` (`mvn package -DskipTests`) → `Publish Artifact to Artifactory` (`rtUpload`).
3. **SonarQube (`sonar-project.properties`):** Project key `carbon-footprint-platform`, JaCoCo XML path `target/site/jacoco/jacoco.xml`.

## Team 15 Members
- Velayudham S (2024510069) — Core Domain & Organization Management Lead
- Balajishesan G (2024510020) — Activity Ingestion & Calculation Engine Lead
- Aswinraj S (2024510046) — Analytics, Trends & Sustainability Recommendations Lead
- Surendar S (2024510011) — Frontend Dashboard & Data Visualization Lead
- Haris V (2024510028) — QA Testing, JaCoCo Coverage & CI/CD DevOps Lead

## Screenshots
<img width="1896" height="760" alt="Screenshot 2026-12-02 191931" src="https://github.com/user-attachments/assets/6559bd6e-1995-4e45-93a8-730f3052826e" />
<img width="1915" height="821" alt="Screenshot 2026-12-02 192053" src="https://github.com/user-attachments/assets/2044ef7d-f63b-45ba-8670-797ea95f2c5f" />
<img width="1912" height="752" alt="Screenshot 2026-12-02 192129" src="https://github.com/user-attachments/assets/7191f51a-3c47-45c3-9f4f-e0beddce542b" />

<img width="1903" height="745" alt="Screenshot 2026-12-02 192152" src="https://github.com/user-attachments/assets/decd9515-9fa0-4de5-ad76-0e0ba9f62630" />
<img width="1902" height="698" alt="Screenshot 2026-12-02 192216" src="https://github.com/user-attachments/assets/7f520d1a-99e5-4f79-803d-2d56604b617f" />

