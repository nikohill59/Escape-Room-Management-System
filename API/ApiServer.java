package API;

import com.sun.net.httpserver.HttpServer;

import java.time.LocalDateTime;

import Model.Hint;
import Model.Puzzle;
import Model.PuzzleAttempt;
import Model.Session;
import Strategy.StandardScoring;
import enums.SessionStatusEnum;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class ApiServer {

    private static boolean waiverSigned = false;
    private static boolean reservationValid = true;
    private static String reservationDate = "Nov 15, 2026";

    // =====================================================
    // ESCAPE ROOM PUZZLES
    // =====================================================

    // Puzzle 1 hints
    private static final Hint[] libraryHints = {
            new Hint(
                    "H001",
                    "Think about the number of months in a year.",
                    1,
                    5
            ),
            new Hint(
                    "H002",
                    "The answer is a number.",
                    2,
                    5
            ),
            new Hint(
                    "H003",
                    "There are twelve months in a year.",
                    3,
                    10
            )
    };

    // Puzzle 1
    private static final Puzzle libraryPuzzle = new Puzzle(
            "P001",
            "Calendar Puzzle",
            "How many months are there in a year?",
            new String[]{"12", "twelve"},
            "Easy",
            100,
            libraryHints
    );

    // Puzzle 2 hints
    private static final Hint[] instrumentHints = {
            new Hint(
                    "H004",
                    "Think about a musical instrument.",
                    1,
                    5
            ),
            new Hint(
                    "H005",
                    "It has black and white keys.",
                    2,
                    10
            )
    };

    // Puzzle 2
    private static final Puzzle instrumentPuzzle = new Puzzle(
            "P002",
            "Instrument Puzzle",
            "What has keys but cannot open locks?",
            new String[]{"piano"},
            "Easy",
            100,
            instrumentHints
    );

    // =====================================================
    // ESCAPE ROOM SESSION STATE
    // =====================================================

    private static Session currentSession;
    private static PuzzleAttempt currentAttempt;

    private static int currentPuzzle = 1;
    private static int attempts = 0;
    private static int hintsUsed = 0;

    private static long sessionStartTime = 0;

    public static void main(String[] args) throws IOException {

        // Create server on port 8080
        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080),
                0
        );

        // =====================================================
        // COMPLETE WAIVER ENDPOINT
        // =====================================================

        server.createContext("/api/waiver", exchange -> {

            exchange.getResponseHeaders().add(
                    "Access-Control-Allow-Origin",
                    "*"
            );

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {

                waiverSigned = true;

                String response =
                        """
                        {
                            "waiverSigned": true
                        }
                        """;

                exchange.getResponseHeaders().add(
                        "Content-Type",
                        "application/json"
                );

                exchange.sendResponseHeaders(
                        200,
                        response.getBytes().length
                );

                OutputStream output = exchange.getResponseBody();
                output.write(response.getBytes());
                output.close();

            } else {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
            }
        });

        // =====================================================
        // CANCEL RESERVATION ENDPOINT
        // =====================================================

        server.createContext("/api/cancel-reservation", exchange -> {

            exchange.getResponseHeaders().add(
                    "Access-Control-Allow-Origin",
                    "*"
            );

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {

                // Java now remembers that the reservation is cancelled
                reservationValid = false;

                String response =
                        """
                        {
                            "reservationValid": false
                        }
                        """;

                exchange.getResponseHeaders().add(
                        "Content-Type",
                        "application/json"
                );

                exchange.sendResponseHeaders(
                        200,
                        response.getBytes().length
                );

                OutputStream output = exchange.getResponseBody();
                output.write(response.getBytes());
                output.close();

            } else {

                exchange.sendResponseHeaders(405, -1);
                exchange.close();
            }
        });


        // =====================================================
        // RESERVATION ENDPOINT
        // =====================================================

        server.createContext("/api/reservation", exchange -> {

            // JSON reservation data
            String response =
                    """
                    {
                        "room": "The Library",
                        "date": "%s",
                        "team": "The Brainy Bunch",
                        "reservationValid": %s,
                        "waiverSigned": %s
                    }
                    """.formatted(
                            reservationDate,
                            reservationValid,
                            waiverSigned
                    );

            // Allow frontend to communicate with Java
            exchange.getResponseHeaders().add(
                    "Access-Control-Allow-Origin",
                    "*"
            );

            // Tell browser this response contains JSON
            exchange.getResponseHeaders().add(
                    "Content-Type",
                    "application/json"
            );

            exchange.sendResponseHeaders(
                    200,
                    response.getBytes().length
            );

            OutputStream output = exchange.getResponseBody();

            output.write(response.getBytes());

            output.close();
        });

        // =====================================================
        // SAVE RESERVATION ENDPOINT
        // =====================================================

        server.createContext("/api/save-reservation", exchange -> {

            exchange.getResponseHeaders().add(
                    "Access-Control-Allow-Origin",
                    "*"
            );

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {

                // Read the date sent by TypeScript
                String newDate = new String(
                        exchange.getRequestBody().readAllBytes()
                );

                // Save new reservation information in Java
                reservationDate = newDate;
                reservationValid = true;

                String response =
                        """
                        {
                            "date": "%s",
                            "reservationValid": true,
                            "waiverSigned": %s
                        }
                        """.formatted(
                                reservationDate,
                                waiverSigned
                        );

                exchange.getResponseHeaders().add(
                        "Content-Type",
                        "application/json"
                );

                exchange.sendResponseHeaders(
                        200,
                        response.getBytes().length
                );

                OutputStream output = exchange.getResponseBody();
                output.write(response.getBytes());
                output.close();

            } else {

                exchange.sendResponseHeaders(405, -1);
                exchange.close();
            }
        });

        // =====================================================
        // START SESSION VALIDATION ENDPOINT
        // =====================================================

        server.createContext("/api/start-session", exchange -> {

            exchange.getResponseHeaders().add(
                    "Access-Control-Allow-Origin",
                    "*"
            );

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {

                // Check reservation and waiver
                boolean canStart =
                        reservationValid && waiverSigned;

                if (canStart) {

                    // Reset frontend/session counters
                    currentPuzzle = 1;
                    attempts = 0;
                    hintsUsed = 0;

                    // Create a real Session using the Strategy pattern
                    currentSession = new Session(
                            "WEB001",
                            SessionStatusEnum.ACTIVE,
                            LocalDateTime.now(),
                            null,
                            new StandardScoring()
                    );

                    // Begin Puzzle 1
                    currentAttempt =
                            currentSession.startPuzzleAttempt(
                                    libraryPuzzle
                            );

                    // Used for the completion-time display
                    sessionStartTime =
                            System.currentTimeMillis();
                }

                String response =
                        """
                        {
                            "canStart": %s,
                            "reservationValid": %s,
                            "waiverSigned": %s
                        }
                        """.formatted(
                                canStart,
                                reservationValid,
                                waiverSigned
                        );

                exchange.getResponseHeaders().add(
                        "Content-Type",
                        "application/json"
                );

                exchange.sendResponseHeaders(
                        200,
                        response.getBytes().length
                );

                OutputStream output =
                        exchange.getResponseBody();

                output.write(response.getBytes());
                output.close();

            } else {

                exchange.sendResponseHeaders(405, -1);
                exchange.close();
            }
        });

        // =====================================================
        // SUBMIT PUZZLE ANSWER ENDPOINT
        // =====================================================

        server.createContext("/api/submit-answer", exchange -> {

            exchange.getResponseHeaders().add(
                    "Access-Control-Allow-Origin",
                    "*"
            );

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {

                // Read answer from TypeScript
                String answer = new String(
                        exchange.getRequestBody().readAllBytes()
                ).trim();

                boolean correct = false;
                boolean sessionComplete = false;

                int completionSeconds = 0;
                int finalScore = 0;

                // Make sure a session actually exists
                if (currentSession != null &&
                        currentAttempt != null) {

                    // Every submitted answer counts as an attempt
                    attempts++;

                    // Let the Session model check the answer
                    correct =
                            currentSession.submitAnswer(
                                    currentAttempt,
                                    answer
                            );

                    // -------------------------------------------------
                    // Correct Puzzle 1 → Start Puzzle 2
                    // -------------------------------------------------

                    if (correct && currentPuzzle == 1) {

                        currentPuzzle = 2;

                        currentAttempt =
                                currentSession.startPuzzleAttempt(
                                        instrumentPuzzle
                                );
                    }

                    // -------------------------------------------------
                    // Correct Puzzle 2 → Finish Session
                    // -------------------------------------------------

                    else if (correct && currentPuzzle == 2) {

                        sessionComplete = true;

                        // Let Session calculate the score
                        // using StandardScoring
                        currentSession.completeSession();

                        finalScore =
                                currentSession.getFinalScore();

                        // Calculate elapsed session time
                        long elapsedMilliseconds =
                                System.currentTimeMillis()
                                        - sessionStartTime;

                        completionSeconds =
                                (int) (
                                        elapsedMilliseconds
                                                / 1000
                                );
                    }
                }

                String response =
                        """
                        {
                            "correct": %s,
                            "currentPuzzle": %s,
                            "attempts": %s,
                            "hintsUsed": %s,
                            "sessionComplete": %s,
                            "completionSeconds": %s,
                            "finalScore": %s
                        }
                        """.formatted(
                                correct,
                                currentPuzzle,
                                attempts,
                                hintsUsed,
                                sessionComplete,
                                completionSeconds,
                                finalScore
                        );

                exchange.getResponseHeaders().add(
                        "Content-Type",
                        "application/json"
                );

                exchange.sendResponseHeaders(
                        200,
                        response.getBytes().length
                );

                OutputStream output =
                        exchange.getResponseBody();

                output.write(response.getBytes());
                output.close();

            } else {

                exchange.sendResponseHeaders(405, -1);
                exchange.close();
            }
        });

        // =====================================================
        // GET HINT ENDPOINT
        // =====================================================

        server.createContext("/api/get-hint", exchange -> {

            exchange.getResponseHeaders().add(
                    "Access-Control-Allow-Origin",
                    "*"
            );

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {

                String hintText;

                // Maximum of 3 hints during the entire session
                if (currentSession != null &&
                        currentAttempt != null &&
                        hintsUsed < 3) {

                    // Ask the Session model for the next hint
                    Hint hint =
                            currentSession.useHint(
                                    currentAttempt
                            );

                    if (hint != null) {

                        hintsUsed++;

                        hintText =
                                "Hint: " + hint.getText();

                    } else {

                        hintText =
                                "No more hints available.";
                    }

                } else {

                    hintText =
                            "No more hints available.";
                }

                String response =
                        """
                        {
                            "hint": "%s",
                            "hintsUsed": %s
                        }
                        """.formatted(
                                hintText,
                                hintsUsed
                        );

                exchange.getResponseHeaders().add(
                        "Content-Type",
                        "application/json"
                );

                exchange.sendResponseHeaders(
                        200,
                        response.getBytes().length
                );

                OutputStream output =
                        exchange.getResponseBody();

                output.write(response.getBytes());
                output.close();

            } else {

                exchange.sendResponseHeaders(405, -1);
                exchange.close();
            }
        });

        // =====================================================
        // LEADERBOARD ENDPOINT
        // =====================================================

        server.createContext("/api/leaderboard", exchange -> {

            exchange.getResponseHeaders().add(
                    "Access-Control-Allow-Origin",
                    "*"
            );

            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {

                int playerScore = 0;

                // Use the real score from the completed session
                if (currentSession != null) {
                    playerScore = currentSession.getFinalScore();
                }

                // Demo leaderboard competitor
                int puzzleMastersScore = 160;

                String response;

                // The Brainy Bunch ranks first
                if (playerScore >= puzzleMastersScore) {

                    response =
                            """
                            {
                                "room": "The Library",
                                "entries": [
                                    {
                                        "rank": 1,
                                        "team": "The Brainy Bunch",
                                        "score": %s
                                    },
                                    {
                                        "rank": 2,
                                        "team": "Puzzle Masters",
                                        "score": %s
                                    }
                                ]
                            }
                            """.formatted(
                                    playerScore,
                                    puzzleMastersScore
                            );

                }

                // Puzzle Masters ranks first
                else {

                    response =
                            """
                            {
                                "room": "The Library",
                                "entries": [
                                    {
                                        "rank": 1,
                                        "team": "Puzzle Masters",
                                        "score": %s
                                    },
                                    {
                                        "rank": 2,
                                        "team": "The Brainy Bunch",
                                        "score": %s
                                    }
                                ]
                            }
                            """.formatted(
                                    puzzleMastersScore,
                                    playerScore
                            );
                }

                exchange.getResponseHeaders().add(
                        "Content-Type",
                        "application/json"
                );

                exchange.sendResponseHeaders(
                        200,
                        response.getBytes().length
                );

                OutputStream output =
                        exchange.getResponseBody();

                output.write(response.getBytes());
                output.close();

            } else {

                exchange.sendResponseHeaders(405, -1);
                exchange.close();
            }
        });

        // =====================================================
        // START SERVER
        // =====================================================

        server.start();

        System.out.println(
                "Java API running at http://localhost:8080"
        );
    }
}