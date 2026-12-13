const crypto = require('node:crypto');

function randInt(min, max) {
  return crypto.randomInt(min, max + 1);
}

function shuffle(arr) {
  const copy = [...arr];
  for (let i = copy.length - 1; i > 0; i--) {
    const j = crypto.randomInt(0, i + 1);
    [copy[i], copy[j]] = [copy[j], copy[i]];
  }
  return copy;
}

function generateQuestion() {
  const ops = ['+', '-', '×', '÷'];
  const op = ops[crypto.randomInt(0, ops.length)];

  let a;
  let b;
  let answer;

  if (op === '+') {
    a = randInt(2, 60);
    b = randInt(2, 60);
    answer = a + b;
  } else if (op === '-') {
    a = randInt(12, 99);
    b = randInt(2, a - 1);
    answer = a - b;
  } else if (op === '×') {
    a = randInt(2, 16);
    b = randInt(2, 15);
    answer = a * b;
  } else {
    b = randInt(2, 12);
    answer = randInt(2, 15);
    a = b * answer;
  }

  const options = new Set([answer]);
  let guard = 0;
  while (options.size < 4 && guard < 50) {
    guard++;
    const delta = randInt(-12, 12);
    if (delta === 0) continue;
    const candidate = answer + delta;
    if (candidate >= 0) {
      options.add(candidate);
    }
  }
  let fallback = 1;
  while (options.size < 4) {
    options.add(answer + fallback++);
  }

  return {
    id: crypto.randomUUID(),
    prompt: `${a} ${op} ${b} = ?`,
    options: shuffle([...options]),
    correctAnswer: answer,
  };
}

module.exports = {
  generateQuestion,
};
