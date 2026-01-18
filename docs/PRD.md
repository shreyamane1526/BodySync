# BodySync — Developer Requirements Document (PRD)

Last updated: 2026-01-17

## 1) Purpose

This PRD defines the Minimum Viable Product (MVP) for BodySync — a mobile app that combines personalized diet and exercise planning with lightweight on-device AI, social features and gamification. The goal is to ship an Android MVP that demonstrates core value: onboarding -> personalized daily diet plan -> food search & logging -> exercise logging -> simple leaderboard and local AI chat/nutrition stubs.

Target platform: Android (initial). Backend: Firebase (Auth + Firestore + Storage).


## 2) Key objectives

- Let users create a profile and goals (weight loss/gain, muscle gain).
- Provide a personalized daily calorie + macro target.
- Allow users to search foods (local DB), add to meals, and save daily diet plans.
- Provide exercise library and let users log workouts to earn points.
- Basic social: friends list (invite/stub), leaderboards.
- Local AI stubs: canned chatbot and a TFLite nutrition estimator wrapper (placeholder model included).

Success criteria (MVP):
- New user can sign up (email), complete onboarding, and store profile in Firestore.
- User can search the local food DB, add items to today's meal, and persist the DietPlan.
- User can view exercise list, log a workout, and see leaderboard points updated.
- Local chatbot answers canned questions; NutritionEstimator wrapper invocation does not crash.


## 3) User personas

- Persona A — Priya (Weight Loss): 28, busy professional, wants simple calorie guidance and quick workouts. Prioritizes calorie & carbs control.
- Persona B — Arjun (Muscle Gain): 24, gym-goer, wants protein-first diet suggestions and exercise plans for hypertrophy.
- Persona C — Neha (Casual): 35, social motivator; uses leaderboards and streaks to stay engaged.


## 4) MVP feature list (prioritized)

Must-have (MVP):
- Onboarding (gender, DOB, height, current weight, goal weight, activity level, goal type)
- Auth: Email/password (Firebase)
- Profile storage in Firestore
- Local food DB (assets/food_db.json) with substring search
- Diet screen: search -> add food -> build meals -> save DietPlan to Firestore
- Exercise library: list + log workout -> save exerciseLogs
- Leaderboard: read/write simple `leaderboards/{period}/users/{uid}`
- Local Chatbot: canned Q/A via `assets/chat_knowledge.json`
- NutritionEstimator wrapper (TFLite placeholder) with graceful fallback
- Basic points system: points for logging meals & workouts

Nice-to-have (post-MVP):
- Google/Apple sign-in
- Real TFLite models with quantized weights
- Exercise demo videos (hosted in Storage)
- Friend invites & real-time competitions
- Advanced AI features (form correction, recipe generation)


## 5) Major user flows & stories

- Signup & Onboarding
  - As a new user I can sign up with email and enter my profile details so the app can compute my targets.
  - Acceptance: a `users/{uid}` doc exists with profile fields.

- Diet search & plan
  - As a user I can search for a food item and add it to Breakfast/Lunch/Dinner/Snacks for today.
  - Acceptance: `dietPlans/{userId}/days/{yyyy-MM-dd}` contains the added Meal and FoodItems.

- Exercise logging & points
  - As a user I can log a completed exercise and receive points which are shown on the leaderboard.
  - Acceptance: `exerciseLogs/{userId}/logs/{logId}` exists and leaderboard entry updated.

- AI chat (basic)
  - As a user I can ask simple nutrition/workout questions and receive canned helpful answers.
  - Acceptance: chat UI returns answers from `chat_knowledge.json`.


## 6) Data model (high-level)

Collections (Firestore):
- `users/{uid}`: profile (uid, email, name, dob, gender, height, weight, goal, goalWeight, activityLevel, levelPoints, friends[])
- `dietPlans/{userId}/days/{date}`: DietPlan (meals[] -> Meal -> FoodItem)
- `exerciseLogs/{userId}/logs/{logId}`: log entries (exerciseId, duration, calories, timestamp, points)
- `exercises/{exerciseId}`: exercise metadata (name, muscleGroups, difficulty, duration, caloriesApprox, videoRef)
- `leaderboards/{period}/users/{uid}`: leaderboard entry (score, streak, caloriesBurned, weightChange)
- `notes/{userId}/entries/{noteId}`: freeform notes

Local assets:
- `app/src/main/assets/food_db.json` (food list)
- `app/src/main/assets/chat_knowledge.json` (QA pairs)
- `app/src/main/assets/nutrition_model.tflite` (placeholder)

Security rules: Start with permissive rules during dev (only allow access to authenticated user's subcollections) and tighten before public release. Plan to add rules later in `firestore.rules`.


## 7) Non-functional requirements

- Offline: Local food search must work offline via bundled JSON.
- Performance: App startup < 2s on modern devices; TFLite inference must be fast (<50ms for small models).
- Privacy: No PII sent to 3rd-party AI services; all AI is local or canned in MVP. Data retention per user choice.
- Minimum Android SDK: API 24+ (configurable).


## 8) Analytics & KPIs

Track these (initial):
- Signups per week
- DAU/MAU
- Avg meals logged per user/day
- Avg workouts logged per user/week
- Retention (7d, 30d)
- Conversion to friends/invites


## 9) Acceptance criteria & release checklist (MVP)

- Core flows implemented and manually tested on emulator/device: onboarding, diet plan save/retrieve, exercise log + leaderboard, chat returns canned answers.
- App builds successfully in debug mode and runs on emulator.
- README with setup and where to put `google-services.json`.
- Basic unit tests for repository functions or ViewModel logic (at least smoke tests).


## 10) 4‑week implementation roadmap (summary)

Week 1 (Foundations): PRD sign-off, Firebase project & config, data models, FirestoreRepository, onboarding UI & saving profile.

Week 2 (Diet module): Local food DB, search, diet UI, save DietPlan, chat stub.

Week 3 (Exercise & gamification): Exercise library, log workouts, points calc, leaderboard.

Week 4 (Polish & AI stubs): NutritionEstimator wrapper placeholder, unit tests, README, UX polish, smoke tests.

(See `docs/ROADMAP.md` for full details if needed.)


## 11) Risks & mitigation

- Model mismatch: Ensure TFLite wrappers include clear preprocessing docs. Mitigation: start with canned outputs.
- Security & privacy: Firebase rules must be implemented before public release.
- Scope creep: Enforce strict MVP scope; defer advanced AI/features to later sprints.


## 12) Next deliverables

Recommended next items to produce (order):
1. Database schema + sample documents + security rules (Firestore)
2. SRS / Tech spec (detailed architecture & module contracts)
3. Wireframes / UI mockups (for dev handoff)
4. MVP repo scaffold & code files (if not already present)


## 13) Owner & contact

Product owner: (You) — provide sign-off on PRD and priorities.
Development lead: TBD


---

If you want, I will now:
- Create `docs/PRD.md` in the repo (done), and also generate `docs/DB_SCHEMA.md` or `firestore.rules` next; or
- Generate the Database Schema file (`docs/DB_SCHEMA.md`) and create Firestore sample documents under `tools/sample-data/`.

Which of these should I create next? Reply with: `DB_SCHEMA`, `SRS`, `WIREFRAMES`, or `SCAFFOLD` and I will generate and add the files into the project.
