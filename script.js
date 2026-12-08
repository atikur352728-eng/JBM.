let startTime = null;
let timerId = null;

const typedBox = document.getElementById("typedBox");

function checkTyping() {

    const target = document.getElementById("targetText").innerText.trim();
    const typed = typedBox.value;

    if (!startTime && typed.length > 0) {

        startTime = Date.now();

        timerId = setInterval(() => {

            const elapsedSec = Math.floor(
                (Date.now() - startTime) / 1000
            );

            document.getElementById("sec").innerText = elapsedSec;

            calcResult(target, typedBox.value, elapsedSec);

        }, 1000);
    }

    const elapsedSec = startTime
        ? Math.max(1, Math.floor((Date.now() - startTime) / 1000))
        : 1;

    calcResult(target, typed, elapsedSec);
}

function calcResult(target, typed, elapsedSec) {

    let correct = 0;

    for (let i = 0; i < typed.length; i++) {

        if (typed[i] === target[i]) {
            correct++;
        }
    }

    const minutes = elapsedSec / 60;

    const wpm = Math.round((correct / 5) / minutes);

    const accuracy = typed.length > 0
        ? Math.round((correct / typed.length) * 100)
        : 100;

    document.getElementById("wpm").innerText = wpm;

    document.getElementById("acc").innerText = accuracy;
}