// Number and label formatting shared by the pages.

/** Basis points as a percentage with two decimals: 9500 -> "95.00%" (design §12.1). */
export function percent(basisPoints) {
  return `${(basisPoints / 100).toFixed(2)}%`;
}

export function number(n) {
  return Number(n).toLocaleString('en-GB');
}

export function plus(level) {
  return `+${level}`;
}

const TYPES = {
  MULTIPLE_CHOICE: 'Multiple choice',
  PREDICT_OUTPUT: 'Predict the output',
  SPOT_THE_BUG: 'Spot the bug',
  FILL_IN_THE_BLANK: 'Fill in the blank',
  ORDER_LINES: 'Order the lines',
  WORKPLACE_SCENARIO: 'Workplace decision',
};

export function challengeType(type) {
  return TYPES[type] || type;
}

const FAILURE = {
  KEPT: 'The item keeps its level; only the materials are spent.',
  RESET: 'The item falls back to +0.',
  DESTROYED: 'The item is destroyed.',
};

export function failureText(band) {
  return FAILURE[band] || band;
}

const SLOT = { KEYBOARD: 'Keyboard', MONITOR: 'Monitor', MUG: 'Mug', CHAIR: 'Chair', PLANT: 'Plant' };

export function slot(name) {
  return SLOT[name] || name;
}

const GLOW = { NONE: 'None', TIER_1: 'Blue', TIER_2: 'Violet', TIER_3: 'Gold', TIER_4: 'Radiant' };

export function glow(tier) {
  return GLOW[tier] || tier;
}

// The level curve of design §10.2: going from level n to n + 1 costs (n + 9)^2 XP.
export function xpThreshold(level) {
  let total = 0;
  for (let n = 1; n < level; n++) total += (n + 9) * (n + 9);
  return total;
}
