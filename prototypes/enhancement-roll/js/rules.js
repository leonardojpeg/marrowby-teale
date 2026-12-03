// Alchemy rules as far as the prototype needs them (Req 20, D38).
// The numbers below are PLACEHOLDERS so the box can show a believable chance
// and cost. The real success-rate and cost tables belong to the design and
// live in server configuration (D38, D50, D114, D137). In the product the
// server rolls (Req 20.11); here the browser rolls, only for "Random" mode.

window.RollRules = (function () {
  // Base success chance in percent, by target level. ~95% at +1 to ~3% at +15 (Req 20.4).
  const BASE_CHANCE = { 1: 95, 2: 90, 3: 85, 4: 70, 5: 60, 6: 50, 7: 40, 8: 32, 9: 25,
    10: 18, 11: 13, 12: 9, 13: 6, 14: 4, 15: 3 };
  // Coffee Beans per attempt, rising with the target (Req 20.15).
  const BEAN_COST = { 1: 1, 2: 1, 3: 1, 4: 2, 5: 2, 6: 3, 7: 3, 8: 4, 9: 5,
    10: 6, 11: 7, 12: 8, 13: 10, 14: 12, 15: 15 };
  const FAILSTACK_BONUS = 1.0;  // percentage points per failstack (placeholder)
  const LUCKY_COMMIT_BONUS = 5; // percentage points (placeholder)

  function zone(target) {
    if (target <= 3) return 'safe';
    if (target <= 9) return 'reset';
    return 'destroy';
  }

  function chance(target, failstacks, lucky) {
    const base = BASE_CHANCE[target];
    const fs = failstacks * FAILSTACK_BONUS;
    const lc = lucky ? LUCKY_COMMIT_BONUS : 0;
    return { base, failstacks: fs, lucky: lc, total: Math.min(100, base + fs + lc) };
  }

  // Uniform number in [0, 100) from the browser's CSPRNG.
  function roll100() {
    const a = new Uint32Array(1);
    crypto.getRandomValues(a);
    return (a[0] / 4294967296) * 100;
  }

  // mode: 'random' | 'success' | 'fail'. Returns the outcome before any animation plays (Req 28.9).
  //   'success'  item goes to target
  //   'keep'     failed at +1..+3, item keeps its level
  //   'reset'    failed at +4..+9, item resets to +0
  //   'destroy'  failed at +10..+15, item destroyed
  //   'duck'     failed at +4..+15 with a Rubber Duck, item keeps its level, duck spent
  function resolve({ target, mode, chancePct, duck }) {
    const success = mode === 'success' ? true : mode === 'fail' ? false : roll100() < chancePct;
    if (success) return 'success';
    const z = zone(target);
    if (z === 'safe') return 'keep';
    if (duck) return 'duck';
    return z;
  }

  return { BASE_CHANCE, BEAN_COST, zone, chance, resolve };
})();
