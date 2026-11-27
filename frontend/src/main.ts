// ======================================================
// HTML ELEMENTS
// ======================================================

// Login screen
const loginForm = document.getElementById("login-form");
const loginScreen = document.querySelector(".login-screen");

// Reservations screen
const reservationsScreen = document.querySelector(".reservations-screen");
const startSessionButton = document.getElementById("start-session-button");
const viewReservationButton = document.getElementById("view-reservation-button");
const changeReservationButton = document.getElementById("change-reservation-button");
const cancelReservationButton = document.getElementById("cancel-reservation-button");

const reservationStatus = document.getElementById("reservation-status");
const reservationDate = document.getElementById("reservation-date");

const waiverStatus = document.getElementById("waiver-status");
const waiverSuccessMessage = document.getElementById("waiver-success-message");

// Cannot Start Session screen
const cannotStartScreen = document.querySelector(".cannot-start-screen");
const completeWaiverButton = document.getElementById("complete-waiver-button");
const backToReservationsButton = document.getElementById("back-to-reservations-button");

// Change Reservation
const changeReservationPanel = document.getElementById("change-reservation-panel");
const newReservationDate = document.getElementById("new-reservation-date");
const saveReservationChange = document.getElementById("save-reservation-change");
const cancelReservationChange = document.getElementById("cancel-reservation-change");

// Escape Room Session screen
const gameSessionScreen = document.querySelector(".game-session-screen");

const puzzleAnswer = document.getElementById("puzzle-answer");
const submitAnswerButton = document.getElementById("submit-answer-button");
const hintButton = document.getElementById("hint-button");

const hintMessage = document.querySelector(".hint-message");
const incorrectMessage = document.querySelector(".incorrect-message");

const attemptCount = document.getElementById("attempt-count");
const hintCount = document.getElementById("hint-count");

const puzzleNumber = document.querySelector(".puzzle-number");
const puzzleQuestion = document.querySelector(".puzzle-question");

// Session Results screen
const sessionResultsScreen = document.querySelector(".session-results-screen");
const viewLeaderboardButton = document.getElementById("view-leaderboard-button");

const resultAttempts = document.getElementById("result-attempts");
const resultHints = document.getElementById("result-hints");
const completionTime = document.getElementById("completion-time");
const finalScore = document.getElementById("final-score");

// Leaderboard screen
const leaderboardScreen = document.querySelector(".leaderboard-screen");
const doneButton = document.getElementById("done-button");
const leaderboardBody = document.getElementById("leaderboard-body");

// Cancel Reservation
const activeReservationDetails = document.getElementById("active-reservation-details");
const emptyReservationMessage = document.getElementById("empty-reservation-message");
const newReservationButton = document.getElementById("new-reservation-button");

// Session timer
const timeLeft = document.getElementById("time-left");


// ======================================================
// PROGRAM STATE
// ======================================================

// Reservation and waiver status
let reservationValid = true;
let creatingNewReservation = false;
let waiverSigned = false;

// Escape room session information
let attempts = 0;
let hintsUsed = 0;
let currentPuzzle = 1;

// Escape Room Timer
let secondsRemaining = 60 * 60; // 60 minutes
let timerInterval: number | undefined;

interface ReservationData {
    room: string;
    date: string;
    team: string;
    reservationValid: boolean;
    waiverSigned: boolean;
}

fetch("http://localhost:8080/api/reservation")
    .then(response => response.json())
    .then((data: ReservationData) => {

        console.log("Reservation from Java:", data);

        // Save Java's values into the frontend state
        reservationValid = data.reservationValid;
        waiverSigned = data.waiverSigned;

        // Update reservation date
        if (reservationDate instanceof HTMLElement) {
            reservationDate.textContent = data.date;
        }

        // Update reservation status
        if (reservationStatus instanceof HTMLElement) {
            reservationStatus.textContent =
                data.reservationValid ? "Confirmed" : "Cancelled";

            if (data.reservationValid) {
                reservationStatus.classList.add("confirmed");
                reservationStatus.classList.remove("cancelled");
            }
        }

        // Update waiver status
        if (waiverStatus instanceof HTMLElement) {

            if (data.waiverSigned) {
                waiverStatus.textContent = "Signed ✓";
                waiverStatus.classList.add("signed");
            } else {
                waiverStatus.textContent = "Not Signed";
                waiverStatus.classList.remove("signed");
            }
        }
    })
    .catch(error => {
        console.error("Could not load reservation:", error);
    });

// ======================================================
// SESSION TIMER
// ======================================================

function startTimer() {

    // Prevent multiple timers from running at once
    if (timerInterval !== undefined) {
        clearInterval(timerInterval);
    }

    timerInterval = window.setInterval(function () {

        secondsRemaining--;

        const minutes = Math.floor(secondsRemaining / 60);
        const seconds = secondsRemaining % 60;

        // Display time as MM:SS
        if (timeLeft instanceof HTMLElement) {
            timeLeft.textContent =
                `${minutes}:${seconds.toString().padStart(2, "0")}`;
        }

        // Time has run out
        if (secondsRemaining <= 0) {

            clearInterval(timerInterval);

            if (timeLeft instanceof HTMLElement) {
                timeLeft.textContent = "0:00";
            }

            if (gameSessionScreen instanceof HTMLElement) {
                gameSessionScreen.style.display = "none";
            }

            if (sessionResultsScreen instanceof HTMLElement) {
                sessionResultsScreen.style.display = "block";
            }
        }

    }, 1000);
}
// ======================================================
// LOGIN FORM
// ======================================================

loginForm?.addEventListener("submit", function (event) {

    // Prevent browser from refreshing the page
    event.preventDefault();

    // Hide Login screen
    if (loginScreen instanceof HTMLElement) {
        loginScreen.style.display = "none";
    }

    // Show Reservations screen
    if (reservationsScreen instanceof HTMLElement) {
        reservationsScreen.style.display = "block";
    }
});


// ======================================================
// START SESSION BUTTON
// ======================================================

startSessionButton?.addEventListener("click", function () {

    fetch("http://localhost:8080/api/start-session", {
        method: "POST"
    })
        .then(response => response.json())
        .then(data => {

            // Keep frontend state synchronized with Java
            reservationValid = data.reservationValid;
            waiverSigned = data.waiverSigned;

            // Hide Reservations screen
            if (reservationsScreen instanceof HTMLElement) {
                reservationsScreen.style.display = "none";
            }

            // Java says the session can start
            if (data.canStart) {

                if (gameSessionScreen instanceof HTMLElement) {
                    gameSessionScreen.style.display = "block";
                }

                // Start countdown when session begins
                startTimer();

            } else {

                // Java says reservation or waiver is invalid
                if (cannotStartScreen instanceof HTMLElement) {
                    cannotStartScreen.style.display = "block";
                }
            }

            console.log(
                "Start Session validation from Java:",
                data
            );
        })
        .catch(error => {
            console.error(
                "Could not validate session:",
                error
            );
        });
});

// ======================================================
// COMPLETE WAIVER BUTTON
// ======================================================

completeWaiverButton?.addEventListener("click", function () {

    fetch("http://localhost:8080/api/waiver", {
        method: "POST"
    })
        .then(response => response.json())
        .then(data => {

            waiverSigned = data.waiverSigned;

            if (waiverStatus instanceof HTMLElement) {
                waiverStatus.textContent = "Signed ✓";
                waiverStatus.classList.add("signed");
            }

            if (waiverSuccessMessage instanceof HTMLElement) {
                waiverSuccessMessage.style.display = "block";
            }

            if (cannotStartScreen instanceof HTMLElement) {
                cannotStartScreen.style.display = "none";
            }

            if (reservationsScreen instanceof HTMLElement) {
                reservationsScreen.style.display = "block";
            }

            console.log("Waiver updated in Java:", data);
        })
        .catch(error => {
            console.error("Could not complete waiver:", error);
        });
});


// ======================================================
// VIEW RESERVATION BUTTON
// ======================================================

viewReservationButton?.addEventListener("click", function () {

    // Read current reservation information from the webpage
    const date = reservationDate?.textContent?.trim();
    const status = reservationStatus?.textContent?.trim();
    const waiver = waiverStatus?.textContent?.trim();

    // Show the details in a popup
    window.alert(
        `Room: The Library\n` +
        `Date: ${date}\n` +
        `Team: The Brainy Bunch\n` +
        `Reservation: ${status}\n` +
        `Waiver: ${waiver}`
    );
});


// ======================================================
// CHANGE RESERVATION BUTTON
// ======================================================

changeReservationButton?.addEventListener("click", function () {

    creatingNewReservation = false;

    if (changeReservationPanel instanceof HTMLElement) {
        changeReservationPanel.style.display = "block";
    }
});


// ======================================================
// SAVE RESERVATION CHANGE BUTTON
// ======================================================

saveReservationChange?.addEventListener("click", function () {

    if (!(newReservationDate instanceof HTMLInputElement)) {
        return;
    }

    if (!(reservationDate instanceof HTMLElement)) {
        return;
    }

    // Get the date selected by the user
    const selectedDate = newReservationDate.value;

    if (selectedDate === "") {
        return;
    }

    // Convert YYYY-MM-DD into a nicer date
    const date = new Date(selectedDate + "T00:00:00");

    const formattedDate =
        date.toLocaleDateString("en-US", {
            month: "short",
            day: "numeric",
            year: "numeric"
        });

    // Send the new date to Java
    fetch("http://localhost:8080/api/save-reservation", {
        method: "POST",
        body: formattedDate
    })
        .then(response => response.json())
        .then(data => {

            // Save Java's updated state
            reservationValid = data.reservationValid;
            waiverSigned = data.waiverSigned;

            // Update the date shown on screen
            reservationDate.textContent = data.date;

            // If this was a brand-new reservation
            if (creatingNewReservation) {

                // Show reservation details again
                if (activeReservationDetails instanceof HTMLElement) {
                    activeReservationDetails.style.display = "block";
                }

                // Hide "No active reservation"
                if (emptyReservationMessage instanceof HTMLElement) {
                    emptyReservationMessage.style.display = "none";
                }

                // Reservation is confirmed again
                if (reservationStatus instanceof HTMLElement) {
                    reservationStatus.textContent = "Confirmed";
                    reservationStatus.classList.remove("cancelled");
                    reservationStatus.classList.add("confirmed");
                }

                // Keep waiver status based on Java
                if (waiverStatus instanceof HTMLElement) {

                    if (data.waiverSigned) {
                        waiverStatus.textContent = "Signed ✓";
                        waiverStatus.classList.add("signed");
                    } else {
                        waiverStatus.textContent = "Not Signed";
                        waiverStatus.classList.remove("signed");
                    }
                }

                // Restore normal buttons
                if (startSessionButton instanceof HTMLElement) {
                    startSessionButton.style.display = "inline-block";
                }

                if (viewReservationButton instanceof HTMLElement) {
                    viewReservationButton.style.display = "inline-block";
                }

                if (changeReservationButton instanceof HTMLElement) {
                    changeReservationButton.style.display = "inline-block";
                }

                if (cancelReservationButton instanceof HTMLElement) {
                    cancelReservationButton.style.display = "inline-block";
                }

                // Hide Make New Reservation
                if (newReservationButton instanceof HTMLElement) {
                    newReservationButton.style.display = "none";
                }

                creatingNewReservation = false;
            }

            // Hide date-change panel
            if (changeReservationPanel instanceof HTMLElement) {
                changeReservationPanel.style.display = "none";
            }

            console.log(
                "Reservation saved in Java:",
                data
            );
        })
        .catch(error => {
            console.error(
                "Could not save reservation:",
                error
            );
        });
});


// ======================================================
// CANCEL RESERVATION CHANGE BUTTON
// ======================================================

cancelReservationChange?.addEventListener("click", function () {

    // Close the change controls without changing anything
    if (changeReservationPanel instanceof HTMLElement) {
        changeReservationPanel.style.display = "none";
    }
});

// ======================================================
// CANCEL RESERVATION BUTTON
// ======================================================

cancelReservationButton?.addEventListener("click", function () {

    const confirmed = window.confirm(
        "Are you sure you want to cancel this reservation?"
    );

    if (!confirmed) {
        return;
    }

    fetch("http://localhost:8080/api/cancel-reservation", {
        method: "POST"
    })
        .then(response => response.json())
        .then(data => {

            // Save Java's updated state
            reservationValid = data.reservationValid;

            // Hide the active reservation information
            if (activeReservationDetails instanceof HTMLElement) {
                activeReservationDetails.style.display = "none";
            }

            // Show "No active reservation"
            if (emptyReservationMessage instanceof HTMLElement) {
                emptyReservationMessage.style.display = "block";
            }

            // Hide normal reservation buttons
            if (startSessionButton instanceof HTMLElement) {
                startSessionButton.style.display = "none";
            }

            if (viewReservationButton instanceof HTMLElement) {
                viewReservationButton.style.display = "none";
            }

            if (changeReservationButton instanceof HTMLElement) {
                changeReservationButton.style.display = "none";
            }

            if (cancelReservationButton instanceof HTMLElement) {
                cancelReservationButton.style.display = "none";
            }

            // Show Make New Reservation
            if (newReservationButton instanceof HTMLElement) {
                newReservationButton.style.display = "inline-block";
            }

            // Hide waiver success message
            if (waiverSuccessMessage instanceof HTMLElement) {
                waiverSuccessMessage.style.display = "none";
            }

            // Hide date panel if open
            if (changeReservationPanel instanceof HTMLElement) {
                changeReservationPanel.style.display = "none";
            }

            console.log(
                "Reservation cancelled in Java:",
                data
            );
        })
        .catch(error => {
            console.error(
                "Could not cancel reservation:",
                error
            );
        });
});
// ======================================================
// MAKE NEW RESERVATION BUTTON
// ======================================================

newReservationButton?.addEventListener("click", function () {

    creatingNewReservation = true;

    if (changeReservationPanel instanceof HTMLElement) {
        changeReservationPanel.style.display = "block";
    }
});

// ======================================================
// SUBMIT PUZZLE ANSWER BUTTON
// ======================================================

submitAnswerButton?.addEventListener("click", function () {

    if (!(puzzleAnswer instanceof HTMLInputElement)) {
        return;
    }

    // Read user's answer
    const answer = puzzleAnswer.value.trim();

    if (answer === "") {
        return;
    }

    // Send answer to Java
    fetch("http://localhost:8080/api/submit-answer", {
        method: "POST",
        body: answer
    })
        .then(response => response.json())
        .then(data => {

            // Keep frontend synchronized with Java
            attempts = data.attempts;
            currentPuzzle = data.currentPuzzle;

            // Update attempt counter
            if (attemptCount instanceof HTMLElement) {
                attemptCount.textContent =
                    attempts.toString();
            }

            // --------------------------------------------------
            // Correct answer
            // --------------------------------------------------

            if (data.correct) {

                // Hide incorrect message
                if (incorrectMessage instanceof HTMLElement) {
                    incorrectMessage.style.display = "none";
                }

                // Clear answer box
                puzzleAnswer.value = "";

                // --------------------------------------------------
                // Final puzzle completed
                // --------------------------------------------------

                if (data.sessionComplete) {

                    if (finalScore instanceof HTMLElement) {
                        finalScore.textContent = data.finalScore.toString();
                    }

                    // Stop session timer
                    if (timerInterval !== undefined) {
                        clearInterval(timerInterval);
                    }

                    // Convert completion time from seconds into MM:SS
                    const minutes = Math.floor(data.completionSeconds / 60);

                    const seconds = data.completionSeconds % 60;

                    if (completionTime instanceof HTMLElement) {
                        completionTime.textContent =
                            `${minutes}:${seconds.toString().padStart(2, "0")}`;
                    }

                    // Hide game screen
                    if (gameSessionScreen instanceof HTMLElement) {
                        gameSessionScreen.style.display = "none";
                    }

                    // Show results
                    if (sessionResultsScreen instanceof HTMLElement) {
                        sessionResultsScreen.style.display = "block";
                    }

                    // Show attempts
                    if (resultAttempts instanceof HTMLElement) {
                        resultAttempts.textContent =
                            attempts.toString();
                    }

                    // Show hints used
                    if (resultHints instanceof HTMLElement) {
                        resultHints.textContent =
                            hintsUsed.toString();
                    }

                }

                // --------------------------------------------------
                // Move to Puzzle 2
                // --------------------------------------------------

                else {

                    if (puzzleNumber instanceof HTMLElement) {
                        puzzleNumber.textContent = "Puzzle 2 of 2";
                    }

                    if (puzzleQuestion instanceof HTMLElement) {
                        puzzleQuestion.textContent = "What has keys but cannot open locks?";
                    }

                    if (hintMessage instanceof HTMLElement) {
                        hintMessage.style.display = "none";
                    }
                }

            }

            // --------------------------------------------------
            // Incorrect answer
            // --------------------------------------------------

            else {

                if (incorrectMessage instanceof HTMLElement) {
                    incorrectMessage.style.display = "block";
                }
            }

            console.log(
                "Puzzle result from Java:",
                data
            );
        })
        .catch(error => {
            console.error(
                "Could not submit answer:",
                error
            );
        });
});

// ======================================================
// GET HINT BUTTON
// ======================================================

hintButton?.addEventListener("click", function () {

    if (!(hintMessage instanceof HTMLElement)) {
        return;
    }

    fetch("http://localhost:8080/api/get-hint", {
        method: "POST"
    })
        .then(response => response.json())
        .then(data => {

            // Keep frontend synchronized with Java
            hintsUsed = data.hintsUsed;

            // Java supplies the hint text
            hintMessage.textContent = data.hint;
            hintMessage.style.display = "block";

            // Update hint counter
            if (hintCount instanceof HTMLElement) {
                hintCount.textContent =
                    hintsUsed.toString();
            }

            console.log(
                "Hint from Java:",
                data
            );
        })
        .catch(error => {
            console.error(
                "Could not get hint:",
                error
            );
        });
});

// ======================================================
// VIEW LEADERBOARD BUTTON
// ======================================================

viewLeaderboardButton?.addEventListener("click", function () {

    fetch("http://localhost:8080/api/leaderboard")
        .then(response => response.json())
        .then(data => {

            if (!(leaderboardBody instanceof HTMLElement)) {
                return;
            }

            // Remove any old rows
            leaderboardBody.innerHTML = "";

            // Add rows returned by Java
            data.entries.forEach(
                (entry: {
                    rank: number;
                    team: string;
                    score: number;
                }) => {

                    const row =
                        document.createElement("tr");

                    row.innerHTML =
                        `
                        <td>${entry.rank}</td>
                        <td>${entry.team}</td>
                        <td>${entry.score}</td>
                        `;

                    leaderboardBody.appendChild(row);
                }
            );

            // Hide results screen
            if (sessionResultsScreen instanceof HTMLElement) {
                sessionResultsScreen.style.display = "none";
            }

            // Show leaderboard screen
            if (leaderboardScreen instanceof HTMLElement) {
                leaderboardScreen.style.display = "block";
            }

            console.log(
                "Leaderboard from Java:",
                data
            );
        })
        .catch(error => {
            console.error(
                "Could not load leaderboard:",
                error
            );
        });
});


// ======================================================
// DONE BUTTON
// ======================================================

doneButton?.addEventListener("click", function () {

    // Hide leaderboard
    if (leaderboardScreen instanceof HTMLElement) {
        leaderboardScreen.style.display = "none";
    }

    // Return to reservations
    if (reservationsScreen instanceof HTMLElement) {
        reservationsScreen.style.display = "block";
    }

    // Reset session variables
    attempts = 0;
    hintsUsed = 0;
    currentPuzzle = 1;

    // Reset session timer
    secondsRemaining = 60 * 60;

    if (timerInterval !== undefined) {
        clearInterval(timerInterval);
    }

    if (timeLeft instanceof HTMLElement) {
        timeLeft.textContent = "60:00";
    }

    // Reset attempt counter
    if (attemptCount instanceof HTMLElement) {
        attemptCount.textContent = "0";
    }

    // Reset hint counter
    if (hintCount instanceof HTMLElement) {
        hintCount.textContent = "0";
    }

    // Reset to Puzzle 1
    if (puzzleNumber instanceof HTMLElement) {
        puzzleNumber.textContent = "Puzzle 1 of 2";
    }

    if (puzzleQuestion instanceof HTMLElement) {
        puzzleQuestion.textContent =
            "How many months are in a year?";
    }

    // Clear answer box
    if (puzzleAnswer instanceof HTMLInputElement) {
        puzzleAnswer.value = "";
    }

    // Hide hint message
    if (hintMessage instanceof HTMLElement) {
        hintMessage.style.display = "none";
    }

    // Hide incorrect message
    if (incorrectMessage instanceof HTMLElement) {
        incorrectMessage.style.display = "none";
    }
});