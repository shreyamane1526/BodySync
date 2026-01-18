# BodySync — Database Schema (Firestore)

This document specifies the Firestore data model, example documents and recommended indexes and security rules for the BodySync MVP.

> Notes:
> - This schema is designed for Firebase Firestore (document DB). If you prefer Supabase/Postgres, I can generate a relational schema.
> - Use `dietPlans/{userId}/days/{date}` to store per-user daily diet plans (date in `yyyy-MM-dd`).

## Collections & document shapes

1) `users/{uid}` — user profile
- Path: `users/{uid}`
- Fields:
  - uid: string (same as doc id)
  - email: string
  - name: string
  - phoneNumber: string (optional)
  - dob: string (yyyy-MM-dd)
  - gender: string ("male"/"female"/"other")
  - heightCm: number (float)
  - weightKg: number (float)
  - goal: string ("lose_weight"/"gain_weight"/"muscle_gain")
  - goalWeightKg: number (float)
  - timeTargetDays: number (int) (optional)
  - activityLevel: string (sedentary/light/moderate/active)
  - levelPoints: number (int)
  - friends: array of user ids (strings)
  - createdAt: timestamp
  - updatedAt: timestamp

Example:
```json
{
  "uid": "uid_abc123",
  "email": "alex@example.com",
  "name": "Alex",
  "dob": "1994-05-21",
  "gender": "male",
  "heightCm": 175.0,
  "weightKg": 82.5,
  "goal": "lose_weight",
  "goalWeightKg": 72.0,
  "timeTargetDays": 120,
  "activityLevel": "moderate",
  "levelPoints": 1500,
  "friends": ["uid_friend1"],
  "createdAt": "2026-01-17T10:20:00Z",
  "updatedAt": "2026-01-17T10:20:00Z"
}
```


2) `dietPlans/{userId}/days/{date}` — daily diet plan
- Path: `dietPlans/{userId}/days/{yyyy-MM-dd}`
- Fields:
  - userId: string
  - date: string (yyyy-MM-dd)
  - meals: array of Meal objects
  - totalCalories: number
  - totalProtein: number
  - totalCarbs: number
  - totalFats: number
  - createdAt: timestamp
  - updatedAt: timestamp

Meal object:
- id: string
- type: string ("breakfast"/"lunch"/"dinner"/"snack")
- items: array of FoodItem
- totalCalories: number

FoodItem object:
- name: string
- calories: number
- protein: number
- carbs: number
- fats: number
- serving: string (e.g., "100g" or "1 cup")

Example:
```json
{
  "userId": "uid_abc123",
  "date": "2026-01-17",
  "meals": [
    {
      "id": "meal_bf_1",
      "type": "breakfast",
      "items": [
        {"name": "Banana", "calories": 89, "protein": 1.1, "carbs": 22.8, "fats": 0.3, "serving": "100g"}
      ],
      "totalCalories": 89
    }
  ],
  "totalCalories": 89,
  "totalProtein": 1.1,
  "totalCarbs": 22.8,
  "totalFats": 0.3,
  "createdAt": "2026-01-17T10:30:00Z"
}
```


3) `exerciseLogs/{userId}/logs/{logId}` — exercise log
- Path: `exerciseLogs/{userId}/logs/{logId}`
- Fields:
  - userId: string
  - exerciseId: string (reference to `exercises` collection, optional)
  - name: string
  - durationMinutes: number
  - caloriesBurned: number
  - difficulty: string
  - timestamp: timestamp
  - pointsAwarded: number

Example:
```json
{
  "userId": "uid_abc123",
  "exerciseId": "ex_pushups_001",
  "name": "Push-ups",
  "durationMinutes": 10,
  "caloriesBurned": 50,
  "difficulty": "beginner",
  "timestamp": "2026-01-17T11:05:00Z",
  "pointsAwarded": 20
}
```


4) `exercises/{exerciseId}` — exercise metadata
- Path: `exercises/{exerciseId}`
- Fields:
  - id: string
  - name: string
  - description: string
  - muscleGroups: array of strings
  - difficulty: string
  - durationMinutes: number
  - caloriesApprox: number
  - videoUrl: string (optional)
  - createdAt, updatedAt

Example:
```json
{
  "id": "ex_pushups_001",
  "name": "Push-ups",
  "description": "Standard push-ups targeting chest and triceps",
  "muscleGroups": ["chest","triceps"],
  "difficulty": "beginner",
  "durationMinutes": 10,
  "caloriesApprox": 50
}
```


5) `leaderboards/{period}/users/{uid}` — leaderboard
- Path: `leaderboards/{period}/users/{uid}` where `period` could be `global`, `weekly-2026-W03`, etc.
- Fields:
  - userId: string
  - displayName: string
  - score: number
  - streak: number
  - caloriesBurned: number
  - weightChange: number

Example:
```json
{
  "userId": "uid_abc123",
  "displayName": "Alex",
  "score": 1520,
  "streak": 7,
  "caloriesBurned": 2000,
  "weightChange": -1.4
}
```


6) `notes/{userId}/entries/{noteId}` — note plan
- Freeform notes; fields: id, userId, title, content, tags[], createdAt


## Indexes (suggested)
- `dietPlans/{userId}/days` query by date: composite index not required if document id is the date.
- `exerciseLogs/{userId}/logs` - order by `timestamp` desc for activity feed.
- `leaderboards/{period}/users` - order by `score` desc.

Create indexes in the Firebase console if queries show a missing-index error.


## Security rules (starter - dev)

The rules below are intentionally permissive for early dev but restrict writes/reads to authenticated users and their own subcollections. Harden these rules before production.

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    // Allow read/write for authenticated users to their own user doc
    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
    }

    // DietPlans: user can read/write only their own days
    match /dietPlans/{userId}/days/{dayId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }

    // Exercise logs: each user can read/write their own logs
    match /exerciseLogs/{userId}/logs/{logId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }

    // Exercises: public read, admin-only write (near-future: add admin claim)
    match /exercises/{exerciseId} {
      allow read: if true;
      allow write: if false; // replace with admin check when ready
    }

    // Leaderboards: public read, server/Cloud Functions write (or limited write)
    match /leaderboards/{period}/users/{uid} {
      allow read: if true;
      allow write: if false; // write via trusted server logic or cloud functions
    }

    // Notes: user-owned
    match /notes/{userId}/entries/{entryId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }

    // Default deny
    match /{document=**} { allow read, write: if false; }
  }
}
```


## Sample development flows
- Onboarding writes to `users/{uid}` (client writes permitted for own user doc)
- Diet save writes to `dietPlans/{uid}/days/{date}` (client writes permitted for own diet plans)
- Exercise log: clients write to `exerciseLogs/{uid}/logs` but leaderboard writes should be performed via Cloud Function or a trusted backend to avoid tampering; for MVP, allow client write but consider server-side verification later.


## Tools & sample-data (local)
Place sample data for dev under `tools/sample-data/` (JSON files provided in this repo). Use these to seed Firestore in dev.


---

Generated by assistant. If you'd like, I can also create `tools/sample-data/*` files and a starter `firestore.rules` file in the repo now. Which would you like me to add: `SAMPLE_DATA` (creates JSON seed files), `FIRESTORE_RULES` (adds `firestore.rules`), or both?
