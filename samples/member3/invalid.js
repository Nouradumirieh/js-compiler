// === CASE 01 - Unterminated double-quoted string

let a = "unfinished;

// === CASE 02 - Unterminated single-quoted string

let b = 'unfinished;

// === CASE 03 - Actual newline inside double-quoted string

let c = "hello
world";

// === CASE 04 - Actual newline inside single-quoted string

let d = 'hello
world';

// === CASE 05 - Unterminated template

let e = `unfinished;

// === CASE 06 - Unclosed substitution

let f = `Hello ${name

// === CASE 07 - Empty substitution

let g = `Hello ${}`;

// === CASE 08 - Incomplete expression

let h = `Result: ${x +}`;

// === CASE 09 - Unterminated nested template

let i = `Outer ${`Inner

// === CASE 10 - Empty nested substitution

let j = `Outer ${`Inner ${}`} End`;

// === CASE 11 - Comment without expression

let k = `Result: ${/* comment */}`;

// === CASE 12 - Escaped closing backtick

let l = `hello\`

// === CASE 13 - Trailing backslash

let m = `hello\
// === CASE 14 - Unterminated multiline comment

/* This comment is not closed