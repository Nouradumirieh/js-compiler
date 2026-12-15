
// Invalid 1: Missing closing parenthesis
if (x > 5 {
    x = 10;
}

// Invalid 2: Missing condition
if () {
    console.log("Error");
}

// Invalid 3: Missing while condition
while () {
    x++;
}

// Invalid 4: Missing for separators
for (let i = 0 i < 10; i++) {
    console.log(i);
}

// Invalid 5: Missing switch expression
switch () {
    case 1:
        break;
}

// Invalid 6: Missing case expression
switch (x) {
    case:
        break;
}

// Invalid 7: Throw without expression
throw;

// Invalid 8: Try without catch or finally
try {
    console.log("test");
}

// Invalid 9: Missing closing brace
if (x > 5) {
    console.log(x);

// Invalid 10: Missing semicolon (ASI not implemented)
let a = 10
