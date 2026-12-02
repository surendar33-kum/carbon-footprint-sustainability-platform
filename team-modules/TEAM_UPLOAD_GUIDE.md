# Team 15 - GitHub Upload & Merge Guide (5 Members)

Each folder inside `team-modules/` already keeps the exact `src/...` directory structure so teammates only need to copy the contents of their folder into their cloned repository root.

## 1. Team Lead: Initialize `main` with `00-base-foundation`
1. All 5 members create their own GitHub accounts.
2. Team Lead creates one shared GitHub repository (e.g., `team15-carbon-footprint-platform`) and adds the other 4 members under **Settings → Collaborators**.
3. Copy the contents of `00-base-foundation/` into a fresh empty folder, then run:
   ```bash
   git init
   git branch -M main
   git add .
   git commit -m "chore: initialize project foundation, models, DTOs, and repositories"
   git remote add origin https://github.com/<team-lead-username>/team15-carbon-footprint-platform.git
   git push -u origin main
   ```

## 2. Each Member: Clone, Copy Your Module, Push Branch, Open PR
Each member does this from their own GitHub account:
```bash
git clone https://github.com/<team-lead-username>/team15-carbon-footprint-platform.git
cd team15-carbon-footprint-platform
git checkout -b <your-branch-name>
```
Copy all files/folders from your assigned `member-X-.../` folder into the repository root (merging `src/` folders when asked), then commit and push:
```bash
git add .
git commit -m "<your-commit-message>"
git push -u origin <your-branch-name>
```
Then open a Pull Request on GitHub into `main`.

## 3. Recommended Merge Order on GitHub
Merge PRs in this order using **Create a merge commit** so every member's individual commits are preserved and `main` always compiles:
1. `member-1-organization-module` -> branch `feature/member1-organization`
2. `member-2-activity-calculation` -> branch `feature/member2-activity-calculation` (pull latest `main` before merging if needed)
3. `member-3-analytics-recommendations` -> branch `feature/member3-analytics`
4. `member-4-dashboard-ui` -> branch `feature/member4-dashboard-ui`
5. `member-5-tests-devops-docs` -> branch `feature/member5-tests-devops-docs`

## 4. Final Verification for Faculty Submission
```bash
git clone https://github.com/<team-lead-username>/team15-carbon-footprint-platform.git verify-app
cd verify-app
mvn clean test jacoco:report
mvn spring-boot:run
```
Open `http://localhost:8080/` in your browser.
