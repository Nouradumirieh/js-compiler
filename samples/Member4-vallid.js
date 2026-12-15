
/* ==========================================
   MEMBER 4 - VALID PARSER TEST CASES
   Statements & Control Flow
   ========================================== */

// 1. Basic statements and blocks

;
let x = 10;
const limit = 100;
var message = "Hello";

{
    let a = 5;
    let b = 10;

    {
        let c = a + b;
        console.log(c);
    }
}

x = x + 1;
x++;
--x;
console.log(x);


// 2. If / Else statements

if (x > 10) {
    console.log("Greater");
}

if (x === 10)
    console.log("Equal");
else
    console.log("Not equal");

// Nested if

if (x > 0) {
    if (x < 100) {
        console.log("Between 0 and 100");
    } else {
        console.log("At least 100");
    }
} else {
    console.log("Negative or zero");
}

// Else if

if (x < 0) {
    console.log("Negative");
} else if (x === 0) {
    console.log("Zero");
} else if (x < 100) {
    console.log("Positive");
} else {
    console.log("Large");
}


// 3. While loop

let counter = 0;

while (counter < 5) {
    console.log(counter);
    counter++;
}

// Nested while

let i = 0;

while (i < 3) {
    let j = 0;

    while (j < 3) {
        console.log(i, j);
        j++;
    }

    i++;
}


// 4. Do While loop

let number = 0;

do {
    console.log(number);
    number++;
} while (number < 5);

// Do while with block

do {
    number--;
} while (number > 0);


// 5. Classic For loop

for (let i = 0; i < 10; i++) {
    console.log(i);
}

// For with multiple variables

for (let i = 0, j = 10; i < j; i++, j--) {
    console.log(i, j);
}

// For with missing initializer

let k = 0;

for (; k < 5; k++) {
    console.log(k);
}

// For with missing condition

for (let m = 0; ; m++) {
    if (m > 5) {
        break;
    }
}

// For with missing update

for (let n = 0; n < 5;) {
    n++;
}


// 6. For In loop

const person = {
    name: "Ali",
    age: 20
};

for (let key in person) {
    console.log(key);
}

// For In with var

for (var property in person) {
    console.log(property);
}


// 7. For Of loop

const numbers = [10, 20, 30, 40];

for (let value of numbers) {
    console.log(value);
}

// For Of with const

for (const item of numbers) {
    console.log(item);
}


// 8. Switch / Case / Default

let grade = 85;

switch (grade) {
    case 100:
        console.log("Perfect");
        break;

    case 90:
        console.log("Excellent");
        break;

    case 85:
        console.log("Very Good");
        break;

    default:
        console.log("Try again");
}

// Switch with multiple cases

switch (x) {
    case 1:
    case 2:
    case 3:
        console.log("Small number");
        break;

    default:
        console.log("Other number");
}


// 9. Break and Continue

for (let i = 0; i < 10; i++) {
    if (i === 5) {
        break;
    }

    console.log(i);
}

for (let i = 0; i < 10; i++) {
    if (i % 2 === 0) {
        continue;
    }

    console.log(i);
}


// 10. Return statements inside functions

function add(a, b) {
    return a + b;
}

function checkNumber(n) {
    if (n > 0) {
        return "Positive";
    }

    return "Not positive";
}

function emptyReturn() {
    return;
}


// 11. Throw statement

function validateAge(age) {
    if (age < 0) {
        throw new Error("Invalid age");
    }

    return true;
}


// 12. Debugger statement

debugger;


// 13. Try / Catch / Finally

try {
    validateAge(-5);
} catch (error) {
    console.log(error);
} finally {
    console.log("Validation finished");
}

// Optional catch binding

try {
    console.log("Testing");
} catch {
    console.log("An error occurred");
}


// 14. Nested try / catch

try {
    try {
        throw new Error("Inner error");
    } catch (error) {
        console.log(error);
    }
} finally {
    console.log("Outer finally");
}


// 15. Complex nested control flow

for (let i = 0; i < 5; i++) {
    if (i % 2 === 0) {
        while (x > 0) {
            x--;

            if (x === 2) {
                continue;
            }

            if (x === 1) {
                break;
            }
        }
    } else {
        switch (i) {
            case 1:
                console.log("One");
                break;

            default:
                console.log("Other");
        }
    }
}


// 16. Labelled statements

outerLoop:
for (let i = 0; i < 5; i++) {
    innerLoop:
    for (let j = 0; j < 5; j++) {
        if (i === 2 && j === 2) {
            break outerLoop;
        }
    }
}

// Continue with label

search:
for (let i = 0; i < 5; i++) {
    for (let j = 0; j < 5; j++) {
        if (j === 2) {
            continue search;
        }
    }
}


// 17. With statement (non-strict mode)

const settings = {
    theme: "dark"
};

with (settings) {
    console.log(theme);
}


// 18. Expression statements

x = 5;
x += 10;
x *= 2;

console.log(x);
console.log(10 + 20);
console.log(true && false);
console.log(null ?? "default");


// 19. Empty and nested blocks

{
    {
        {
            ;
        }
    }
}

// End of valid test cases
