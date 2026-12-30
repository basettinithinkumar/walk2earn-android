# Walk2Earn Backend V1

Backend API for the Walk2Earn Android app.

## Stack
- Python 3.12+ recommended
- FastAPI
- SQLAlchemy 2
- PostgreSQL / Neon
- Uvicorn

## Important
The Neon connection string belongs only in `.env`. Never put it in the Android app or commit it to Git.

## Windows setup

From this folder:

```powershell
py -3.12 -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
pip install -r requirements.txt
copy .env.example .env
```

Edit `.env` and put your Neon pooled connection string in `DATABASE_URL`.

Start:

```powershell
uvicorn app.main:app --reload
```

Open:
- http://127.0.0.1:8000/health
- http://127.0.0.1:8000/docs

## Business rule

1,000 verified steps = ₹0.10.

The API stores wallet money in paise (integer):
- 1,000 steps = 10 paise
- 5,000 steps = 50 paise
- 6,000 steps = 60 paise
- 10,000 steps = 100 paise

The server credits only the difference between the user's newly submitted verified step total and the previously accepted total for that day. This prevents repeatedly submitting the same step count from creating duplicate rewards.

## V1 scope

This is a development backend. Authentication is intentionally not implemented yet. V1 uses a `user_id` supplied by the client so we can integrate and test the Android flow first.

Before production, add real authentication, server-side anti-cheat validation, rate limiting, idempotency, audit logging, and secure authorization.
