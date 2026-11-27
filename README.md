Escape Room Management System

A Java and TypeScript escape room management system that handles reservations, waivers, puzzle sessions, scoring, and leaderboard results through a browser-based interface.

This project was developed as part of SER 315 and demonstrates object-oriented design, design patterns, frontend/backend communication, and API-based application architecture.

Features

- Customer login interface
- Reservation viewing, changing, canceling, and recreation
- Waiver completion and validation
- Session start validation
- Timed escape room sessions
- Multiple puzzles with answer validation
- Hint tracking and hint penalties
- Attempt tracking
- Automatic score calculation
- Session completion time tracking
- Dynamic room leaderboard
- Java backend connected to a TypeScript frontend

Technologies

Backend:
- Java
- Java HttpServer
- Object-Oriented Programming

Frontend:
- TypeScript
- HTML
- CSS
- Vite

Architecture

The application separates responsibilities across several packages:

- API — HTTP endpoints used by the frontend
- Controller — application control logic
- Model — domain objects such as sessions, puzzles, reservations, teams, and leaderboards
- Observers — Observer pattern implementation
- Strategy — scoring strategy implementations
- View — Java console-based views
- enums — application status and action enumerations
- frontend — browser-based TypeScript user interface

Design Patterns

Strategy Pattern

The scoring system uses the Strategy pattern through the ScoringStrategy interface.

Two scoring implementations are included:

- StandardScoring
- TimeWeightedScoring

This allows different escape rooms to calculate scores using different rules without changing the core session logic.

Observer Pattern

The session model supports observers through SessionObserver.

Session changes can notify registered observers when events such as puzzle completion or hint usage occur.

Web Application Flow

1. User logs in.
2. User views an escape room reservation.
3. The system verifies that the reservation is valid and the waiver is signed.
4. The user starts the escape room session.
5. The user solves puzzles and may request hints.
6. Attempts and hints are tracked.
7. The backend calculates the final score using a scoring strategy.
8. Completion time and session statistics are displayed.
9. The final score is added to the room leaderboard.

Scoring

The Library currently uses StandardScoring.

Each completed puzzle awards points, while penalties are applied for:

- Incorrect attempts
- Hints used

Example:

Puzzle 1:       100 points
Puzzle 2:       100 points
1 incorrect:    -10 points
1 hint:          -5 points
---------------------------
Final Score:    185 points

## API Endpoints

The Java backend exposes endpoints including:

GET  /api/reservation
POST /api/save-reservation
POST /api/cancel-reservation
POST /api/waiver
POST /api/start-session
POST /api/submit-answer
POST /api/get-hint
GET  /api/leaderboard

Running the Project

1. Start the Java Backend

Open the project in IntelliJ IDEA.

Run:

API/ApiServer.java

The backend runs on:

http://localhost:8080

2. Start the Frontend

Open a terminal in the project directory and enter:

cd frontend
npm install
npm.cmd exec vite

Vite will display the local frontend address, normally:

http://localhost:5173

If that port is already being used, Vite will automatically select another available port.

Project Structure

Escape-Room-Management-System/
├── API/
│   └── ApiServer.java
├── Controller/
├── Model/
├── Observers/
├── Strategy/
│   ├── ScoringStrategy.java
│   ├── StandardScoring.java
│   └── TimeWeightedScoring.java
├── View/
├── enums/
├── frontend/
│   ├── index.html
│   ├── package.json
│   └── src/
│       ├── main.ts
│       └── style.css
├── Main.java
└── README.md

Current Web Demo

The web implementation currently demonstrates the The Library escape room.

Its browser session includes:

- Calendar Puzzle
- Instrument Puzzle
- Three-hint session limit
- Standard scoring
- Dynamic completion time
- Dynamic leaderboard ranking

The leaderboard includes the current team's calculated session score alongside a seeded comparison entry for demonstration purposes.

What I Learned

This project helped reinforce several software engineering concepts, including:

- Separating frontend and backend responsibilities
- Designing HTTP API endpoints
- Applying object-oriented design principles
- Using Strategy and Observer design patterns
- Managing application state across a web interface
- Connecting TypeScript user interactions to Java domain objects
- Debugging communication between independently running frontend and backend applications

Future Improvements

Potential improvements include:

- Persistent database storage
- Full authentication and role authorization
- Multiple browser-selectable escape rooms
- Persistent leaderboard history
- Additional puzzles
- Improved automated testing

Author

Niko Hill

Software Engineering student at Arizona State University
