// ==========================================
// Member 3 - Valid Test Cases
// ==========================================

// A. Single-quoted strings

let a1 = 'hello';
let a2 = 'it\'s working';
let a3 = '';
let a4 = 'He said "hello"';


// B. Double-quoted strings

let b1 = "hello";
let b2 = "hello\nworld";
let b3 = "escaped quote: \"";
let b4 = "";
let b5 = "It's working";


// C. Escape sequences

let c1 = "\n";
let c2 = "\r";
let c3 = "\t";
let c4 = "\b";
let c5 = "\f";
let c6 = "\v";
let c7 = "\0";
let c8 = "\\";
let c9 = '\'';
let c10 = "\"";
let c11 = "\x41";
let c12 = "\u0041";
let c13 = "\u{1F600}";

// Escaped line continuations

let c14 = "hello\
world";

let c15 = 'hello\
world';


// D. Comments

// Single-line comment

/* Multiline comment */

/*
    First line
    Second line
*/

// Empty comments

//
/**/

// Comments between tokens

let /* comment */ d1 = /* comment */ 10;

// Comments between statements

let d2 = "hello";

// Comment between statements

let d3 = "world";

/* Another comment */

let d4 = "AI";

// Comment symbols inside strings

let d5 = "https://example.com";
let d6 = "/* not a comment */";
let d7 = '// not a comment';


// E. Template literals

// Basic template

let e1 = `hello`;

// Empty template

let e2 = ``;

// Multiline template

let e3 = `line 1
line 2`;

// Escaped backticks

let e4 = `Use \`backticks\` here`;

// Escaped dollar sign

let e5 = `Hello \${name}`;

// Dollar sign without substitution

let e6 = `Price: $100`;

// Escaped backslashes

let e7 = `C:\\Users\\Documents`;

// Escape sequences

let e8 = `hello\nworld`;

// One substitution

let e9 = `Hello ${name}`;

// Arithmetic expression

let e10 = `The result is ${x + y}`;

// Multiple substitutions

let e11 = `A ${x + 1} B ${y}`;

// Operator precedence

let e12 = `Result: ${2 + 3 * 4}`;

// Nested expressions containing braces

let e13 = `Value: ${{a: {b: 10}}.a.b}`;

// Nested templates

let e14 = `Outer ${`Inner`} End`;

let e15 = `Outer ${`Inner ${name}`} End`;

let e16 = `Level 1 ${`Level 2 ${`Level 3`}`}`;

let e17 = `Outer ${``} End`;

// Comments inside substitutions

let e18 = `Result: ${10 /* comment */ + 20}`;

let e19 = `Result: ${10 // comment
+ 20}`;

// Comment symbols inside template text

let e20 = `Hello /* world */ // AI`;

// Comment symbols inside string substitution

let e21 = `Value: ${"/* not a comment */"}`;


// Professor's raw-template requirement

var t = `hello\
world
AI`;