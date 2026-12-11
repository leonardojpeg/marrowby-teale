// The alchemy box and the enhancement roll (Req 28, D201), ported from the approved prototype
// (prototypes/enhancement-roll/js/scene.js, design §13.6). Every animation, timing and sound is the prototype's.
// What changed in the port: the chance, the costs and the outcome come only from the server (§13.2). The page
// calls setState() with the server's quote and play() with the stored EnhancementResult; the scene never rolls.
// Asset paths are under /images/ and /sounds/. All timings, colours, intensities and sound picks are read from
// RollTuning.values (roll-tuning.js) at the moment they are used.

const GW = 960, GH = 720;
const IX = 480, IY = 268;              // item slot centre
const SLOT_Y = 526;
const SLOTS = { beans: 330, lucky: 480, duck: 630 };
const CANCEL = { cancelled: true };
// Item art: the code-drawn keyboard is the fallback for every item without its own render (design §13.6).
const ITEM_ART = { item_keyboard: true, item_kenney_keyboard: true, item_kenney_mug: true };
// The server's failure band, in the prototype's zone names.
const ZONE = { KEPT: 'safe', RESET: 'reset', DESTROYED: 'destroy' };
// The server's outcome, in the prototype's outcome names.
const OUTCOME = { SUCCESS: 'success', FAILED_KEPT: 'keep', FAILED_RESET: 'reset', DESTROYED: 'destroy', SAVED_BY_DUCK: 'duck' };
const FX_TEXTURES = ['light_01', 'flare_01', 'star_04', 'star_06', 'spark_05', 'smoke_04', 'smoke_08',
  'circle_05', 'magic_02', 'twirl_02', 'dirt_02'];

const T = () => window.RollTuning.values;
const clamp01 = (v) => Math.max(0, Math.min(1, v));
const rand = (a, b) => a + Math.random() * (b - a);
function lerpColor(a, b, t) {
  const ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
  const br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
  return (Math.round(ar + (br - ar) * t) << 16) | (Math.round(ag + (bg - ag) * t) << 8) | Math.round(ab + (bb - ab) * t);
}
const hex = (n) => '#' + n.toString(16).padStart(6, '0');

function tierFor(level) {
  if (level >= 15) return 4;
  if (level >= 13) return 3;
  if (level >= 10) return 2;
  if (level >= 7) return 1;
  return 0;
}

class AlchemyScene extends Phaser.Scene {
  constructor() { super('alchemy'); }

  preload() {
    FX_TEXTURES.forEach((n) => this.load.image(n, `/images/fx/${n}.png`));
    this.load.image('ui_yellow', '/images/ui/button_yellow.png');
    this.load.image('ui_grey', '/images/ui/button_grey.png');
    this.load.image('ui_slot', '/images/ui/slot.png');
    this.load.image('item_kenney_mug', '/images/items/kenney_mug.png');
    this.load.image('item_kenney_keyboard', '/images/items/kenney_keyboard.png');
    window.ROLL_SOUND_FILES.forEach((n) => this.load.audio(n, `/sounds/${n}.ogg`));
  }

  create() {
    window.RollArt.make(this);
    // Until the page sends the server's state, the box shows an empty slot.
    this.model = { current: 0, failstacks: 0, lucky: false, duck: false, destroyed: true, itemArt: 'item_keyboard',
      itemName: '', quote: null, maxed: false };
    this.busy = false;
    this.token = 0;
    this.fx = [];
    this.shards = [];
    this.rollSounds = [];
    this.buildup = null;
    this.glowOwner = 'idle';
    this.visualLevel = this.model.current;
    this.lastResult = null;

    this.drawBox();
    this.buildItem();
    this.buildSlots();
    this.buildTexts();
    this.buildButtons();

    this.dark = this.add.rectangle(-60, -60, GW + 120, GH + 120, 0x000000, 1).setOrigin(0).setAlpha(0).setDepth(8);
    this.vig = this.add.image(480, 366, 'vignette').setDisplaySize(700, 696).setAlpha(0).setDepth(8);
    this.flashRect = this.add.rectangle(-60, -60, GW + 120, GH + 120, 0xffffff, 1).setOrigin(0).setAlpha(0).setDepth(30)
      .setBlendMode(Phaser.BlendModes.ADD);

    this.refresh();
    this.game.events.emit('alchemy:ready', this);
  }

  // ---------------------------------------------------------------- layout

  drawBox() {
    const g = this.add.graphics().setDepth(1);
    g.fillStyle(0x0d1017, 1); g.fillRect(-60, -60, GW + 120, GH + 120);  // margin for camera shake
    g.fillStyle(0x1f2431, 1); g.fillRoundedRect(130, 18, 700, 696, 18);
    g.lineStyle(3, 0x485169, 1); g.strokeRoundedRect(130, 18, 700, 696, 18);
    g.fillStyle(0x2a3142, 1); g.fillRoundedRect(130, 18, 700, 52, { tl: 18, tr: 18, bl: 0, br: 0 });
    g.fillStyle(0x151922, 1); g.fillRoundedRect(300, 100, 360, 300, 14);   // item slot
    g.lineStyle(2, 0x3a4357, 1); g.strokeRoundedRect(300, 100, 360, 300, 14);
    g.lineStyle(1, 0x2b3242, 1); g.lineBetween(170, 476, 790, 476);
  }

  buildItem() {
    const key = this.model.itemArt;
    this.tierHalo = this.add.image(IX, IY, 'light_01').setDepth(10).setAlpha(0).setBlendMode(Phaser.BlendModes.ADD);
    this.halo = this.add.image(IX, IY, 'light_01').setDepth(10).setAlpha(0).setBlendMode(Phaser.BlendModes.ADD);
    this.item = this.add.image(IX, IY, key).setDepth(11);
    this.glow = null;
    if (this.item.preFX) {
      this.item.preFX.setPadding(40);
      this.glow = this.item.preFX.addGlow(0xffffff, 0, 0, false, 0.1, 16);
    }
    this.shimmer = this.add.image(IX, IY, key).setDepth(12).setAlpha(0).setTintFill(0xffffff).setBlendMode(Phaser.BlendModes.ADD);
    this.whiteCopy = this.add.image(IX, IY, key).setDepth(12).setAlpha(0).setTintFill(0xffffff);
    this.purpleCopy = this.add.image(IX, IY, key).setDepth(12).setAlpha(0).setTintFill(0x7b3fb0);
    this.maskSrc = this.make.image({ x: IX, y: IY, key }, false);
    const mask = this.maskSrc.createBitmapMask();
    this.band = this.add.image(IX, IY, 'band').setDepth(12).setAlpha(0).setBlendMode(Phaser.BlendModes.ADD);
    this.band.setMask(mask);
    this.cracks = this.add.graphics().setDepth(12);
    this.cracks.setMask(mask);
    this.emptyText = this.add.text(IX, IY, 'Slot empty', { fontFamily: 'system-ui, sans-serif', fontSize: '22px', color: '#5d6780' })
      .setOrigin(0.5).setDepth(11).setVisible(false);
    this.tierSparkles = this.add.particles(IX, IY, 'star_06', {
      emitZone: { type: 'random', source: new Phaser.Geom.Ellipse(0, 0, 300, 170) },
      lifespan: 1300, scale: { start: 0.06, end: 0 }, alpha: { start: 0.9, end: 0 },
      speedY: { min: -30, max: -8 }, blendMode: 'ADD', frequency: 200, emitting: false,
    }).setDepth(13);
    this.applyItemArt();
  }

  applyItemArt() {
    const key = this.model.itemArt;
    const src = this.textures.get(key).getSourceImage();
    const sc = Math.min(330 / src.width, 230 / src.height, 1.0 * (key === 'item_keyboard' ? 1 : 99));
    this.itemScale = sc;
    [this.item, this.shimmer, this.whiteCopy, this.purpleCopy, this.maskSrc].forEach((o) => o.setTexture(key).setScale(sc));
    this.tierHalo.setScale(0.95);
  }

  placeItem(dx, dy) {
    [this.item, this.shimmer, this.whiteCopy, this.purpleCopy, this.maskSrc].forEach((o) => o.setPosition(IX + dx, IY + dy));
    this.cracks.setPosition(dx, dy);
  }

  buildSlots() {
    this.slotIcons = {};
    this.slotLabels = {};
    const label = (x, txt) => this.add.text(x, SLOT_Y + 48, txt, {
      fontFamily: 'system-ui, sans-serif', fontSize: '14px', color: '#c8cfdd', align: 'center',
    }).setOrigin(0.5, 0).setDepth(5);
    for (const [name, x] of Object.entries(SLOTS)) {
      const slot = this.add.nineslice(x, SLOT_Y, 'ui_slot', null, 84, 84, 12, 12, 12, 12).setDepth(5);
      if (slot.setTint) slot.setTint(0x4a5366);
      const tex = name === 'beans' ? 'mat_beans' : name === 'lucky' ? 'mat_lucky' : 'mat_duck';
      this.slotIcons[name] = this.add.image(x, SLOT_Y, tex).setDepth(6).setScale(name === 'duck' ? 0.5 : 0.95);
      this.slotLabels[name] = label(x, '');
      if (name !== 'beans') {
        slot.setInteractive({ useHandCursor: true });
        slot.on('pointerup', () => this.game.events.emit('alchemy:toggle', name));
      }
    }
  }

  buildTexts() {
    const f = 'system-ui, "Segoe UI", sans-serif';
    this.add.text(IX, 44, 'ALCHEMY', { fontFamily: f, fontSize: '20px', color: '#e6e9f0', fontStyle: 'bold' }).setOrigin(0.5).setDepth(5);
    this.itemName = this.add.text(IX, 84, '', { fontFamily: f, fontSize: '17px', color: '#aab3c5' }).setOrigin(0.5).setDepth(5);
    this.curText = this.add.text(452, 424, '', { fontFamily: f, fontSize: '40px', color: '#ffffff', fontStyle: 'bold', stroke: '#0d1017', strokeThickness: 5 })
      .setOrigin(1, 0.5).setDepth(20);
    this.arrowText = this.add.text(IX, 424, '\u2192', { fontFamily: f, fontSize: '30px', color: '#7d879c' }).setOrigin(0.5).setDepth(20);
    this.tgtText = this.add.text(508, 424, '', { fontFamily: f, fontSize: '40px', color: '#ffd75e', fontStyle: 'bold', stroke: '#0d1017', strokeThickness: 5 })
      .setOrigin(0, 0.5).setDepth(20);
    this.zoneText = this.add.text(IX, 462, '', { fontFamily: f, fontSize: '14px', color: '#9aa3b5' }).setOrigin(0.5).setDepth(5);
    this.chanceText = this.add.text(IX, 628, '', { fontFamily: f, fontSize: '20px', color: '#e6e9f0', fontStyle: 'bold' }).setOrigin(0.5).setDepth(5);
    this.breakText = this.add.text(IX, 651, '', { fontFamily: f, fontSize: '13px', color: '#8f98ab' }).setOrigin(0.5).setDepth(5);
    this.banner = this.add.text(IX, 128, '', { fontFamily: f, fontSize: '44px', color: '#ffffff', fontStyle: 'bold', stroke: '#0d1017', strokeThickness: 7 })
      .setOrigin(0.5).setDepth(25).setAlpha(0);
    this.bannerSub = this.add.text(IX, 162, '', { fontFamily: f, fontSize: '17px', color: '#e6e9f0', stroke: '#0d1017', strokeThickness: 4 })
      .setOrigin(0.5).setDepth(25).setAlpha(0);
  }

  buildButtons() {
    const f = 'system-ui, "Segoe UI", sans-serif';
    this.fuseBtn = this.add.nineslice(IX, 688, 'ui_yellow', null, 220, 46, 16, 16, 16, 20).setDepth(5).setInteractive({ useHandCursor: true });
    this.fuseLabel = this.add.text(IX, 685, 'FUSE', { fontFamily: f, fontSize: '24px', color: '#3a2a00', fontStyle: 'bold' }).setOrigin(0.5).setDepth(6);
    this.quickBtn = this.add.nineslice(640, 688, 'ui_grey', null, 150, 44, 16, 16, 16, 20).setDepth(5).setInteractive({ useHandCursor: true });
    this.quickLabel = this.add.text(640, 685, 'Quick roll', { fontFamily: f, fontSize: '17px', color: '#2b303b', fontStyle: 'bold' }).setOrigin(0.5).setDepth(6);
    this.fuseBtn.on('pointerup', () => this.game.events.emit('alchemy:fuse', { quick: false }));
    this.quickBtn.on('pointerup', () => this.game.events.emit('alchemy:fuse', { quick: true }));
  }

  // ----------------------------------------------------------- state & UI

  target() { return this.model.current + 1; }

  snapshot() {
    const m = this.model, t = Math.min(15, m.current + 1), q = m.quote;
    return {
      busy: this.busy, current: m.current, target: t, failstacks: m.failstacks, lucky: m.lucky, duck: m.duck,
      destroyed: m.destroyed, itemArt: m.itemArt, zone: q ? ZONE[q.failureBand] : null,
      chance: q ? q.chanceBasisPoints / 100 : 0, lastResult: this.lastResult,
      renderer: this.game.renderer.type === Phaser.WEBGL ? 'webgl' : 'canvas',
    };
  }

  emitState() { this.game.events.emit('alchemy:state', this.snapshot()); }

  // The server's view of the chosen item and the next attempt: { itemName, itemArt, current, failstacks, lucky,
  // duck, destroyed, maxed, quote } where quote is the QuoteResponse (null when there is nothing to quote).
  setState(state) {
    if (this.busy) return;
    const m = this.model;
    const art = ITEM_ART[state.itemArt] ? state.itemArt : 'item_keyboard';
    Object.assign(m, {
      itemName: state.itemName || '', current: state.current | 0, failstacks: state.failstacks | 0,
      lucky: !!state.lucky, duck: !!state.duck, destroyed: !!state.destroyed, maxed: !!state.maxed,
      quote: state.quote || null,
    });
    if (art !== m.itemArt) {
      m.itemArt = art;
      this.applyItemArt();
    }
    this.refresh();
  }

  refresh() {
    const m = this.model, t = Math.min(15, m.current + 1), q = m.quote;
    const z = q ? ZONE[q.failureBand] : (t <= 3 ? 'safe' : t <= 9 ? 'reset' : 'destroy');
    const maxed = m.maxed || m.current >= 15;
    this.visualLevel = m.destroyed ? null : m.current;
    // item visuals back to rest
    this.placeItem(0, 0);
    this.item.setVisible(!m.destroyed).setAlpha(1).clearTint().setScale(this.itemScale);
    [this.shimmer, this.whiteCopy, this.purpleCopy, this.band, this.halo].forEach((o) => o.setAlpha(0));
    this.cracks.clear();
    this.emptyText.setVisible(m.destroyed);
    this.glowOwner = 'idle';

    this.itemName.setText(m.destroyed ? (m.itemName ? `${m.itemName} was destroyed: pick another item` : 'Pick an item to fuse')
      : `${m.itemName} +${m.current}`);
    this.curText.setText(m.destroyed ? '\u2014' : `+${m.current}`).setColor('#ffffff').setScale(1).setAlpha(1).setX(452);
    this.tgtText.setText(maxed ? 'max' : `+${t}`).setAlpha(m.destroyed ? 0.3 : 1);
    this.arrowText.setAlpha(m.destroyed ? 0.3 : 1);
    const zoneMsg = { safe: 'Safe level: a failure only costs the materials', reset: 'Risky: a failure resets the item to +0',
      destroy: 'Danger: a failure destroys the item' };
    const zoneCol = { safe: '#8fd19e', reset: '#f2c46d', destroy: '#ff7b8f' };
    this.zoneText.setText(zoneMsg[z]).setColor(zoneCol[z]);

    // The exact chance in basis points, shown with two decimals (design §12.1); the breakdown is the server's.
    const pct = (bp) => (bp / 100).toFixed(2);
    if (q) {
      this.chanceText.setText(`Success chance ${pct(q.chanceBasisPoints)}%`);
      const parts = [`base ${pct(q.breakdown.baseBasisPoints)}%`];
      if (m.failstacks) parts.push(`${m.failstacks} failstack${m.failstacks > 1 ? 's' : ''} +${pct(q.breakdown.failstackBasisPoints)}%`);
      if (m.lucky) parts.push(`Lucky Commit +${pct(q.breakdown.luckyCommitBasisPoints)}%`);
      this.breakText.setText(parts.join('  \u00b7  ') + `     Failstacks: ${m.failstacks}`);
    } else {
      this.chanceText.setText('');
      this.breakText.setText(`Failstacks: ${m.failstacks}`);
    }
    if (m.destroyed) { this.chanceText.setText('No item in the slot'); this.breakText.setText(`Failstacks: ${m.failstacks} (they carry over to the next item)`); }
    if (maxed && !m.destroyed) { this.chanceText.setText('+15 is the highest level'); }

    const beans = q ? q.coffeeBeans : 0;
    this.slotIcons.beans.setAlpha(1);
    this.slotLabels.beans.setText(q ? `Coffee Beans \u00d7${beans}` : 'Coffee Beans');
    this.slotIcons.lucky.setAlpha(m.lucky ? 1 : 0.18);
    this.slotLabels.lucky.setText(m.lucky ? 'Lucky Commit' : 'Lucky Commit\n(optional, click)');
    const duckUsable = z !== 'safe';
    this.slotIcons.duck.setAlpha(m.duck && duckUsable ? 1 : m.duck ? 0.45 : 0.18).setScale(0.5).clearTint();
    this.slotLabels.duck.setText(!duckUsable ? 'Rubber Duck\n(not needed at +1 to +3)' : m.duck ? 'Rubber Duck' : 'Rubber Duck\n(optional, click)');

    const canFuse = !m.destroyed && !maxed && !!q;
    const quick = canFuse && !q.fullRollRequired;
    this.fuseBtn.setAlpha(canFuse ? 1 : 0.4).setX(quick ? 400 : IX);
    this.fuseLabel.setAlpha(canFuse ? 1 : 0.5).setX(quick ? 400 : IX);
    this.quickBtn.setVisible(quick).setX(600);
    this.quickLabel.setVisible(quick).setX(600);
    this.emitState();
  }

  reducedMotion() { return window.RollPrefs.reducedMotion(); }

  // ------------------------------------------------------------- roll API

  // Plays the roll for an EnhancementResult the server has already stored (design §13.2): the outcome was decided
  // and committed before this is called, so skipping, reloading or closing the page cannot change it (Req 28.9).
  // quick is honoured only where the server allows it (presentation.fullRollRequired false, targets +1 to +3).
  play(result, quick) {
    const m = this.model;
    if (this.busy || !result || !OUTCOME[result.outcome]) return null;
    const from = result.item.levelBefore;
    const target = from + 1;
    const outcome = OUTCOME[result.outcome];
    // The box shows the attempt's starting state, which is also what a "Show result" replay needs.
    Object.assign(m, { current: from, destroyed: false, maxed: false, lucky: result.materialsUsed.luckyCommit,
      duck: result.materialsUsed.rubberDuck, itemName: result.item.name });
    if (m.quote) m.quote = Object.assign({}, m.quote, { coffeeBeans: result.materialsUsed.coffeeBeans });
    this.refresh();
    const s = window.RollTuning.stakes(target);
    this.pending = { target, from, outcome, quick: !!quick && !result.presentation.fullRollRequired, lucky: m.lucky,
      duck: m.duck, chance: result.chanceBasisPoints / 100, s, scale: window.RollTuning.blend(1, T().revealScaleMax, s),
      result };
    this.busy = true;
    this.lastResult = null;
    const token = ++this.token;
    this.emitState();
    this.game.events.emit('alchemy:roll-start', { ...this.pending });
    this.playRoll().then(() => { if (token === this.token) this.finishRoll(); })
      .catch((e) => { if (e !== CANCEL) { console.error(e); if (token === this.token) this.finishRoll(); } });
    return outcome;
  }

  skip() {
    if (!this.busy) return;
    this.token++;
    this.tweens.killAll();
    this.time.removeAllEvents();
    this.cameras.main.resetFX();
    this.finishRoll(true);
  }

  finishRoll(skipped) {
    const p = this.pending, m = this.model, r = p.result;
    // The end state is the server's, not a local computation. Every material placed was spent, the duck included
    // (design §12.2 step 7, Q30); the page re-quotes and calls setState() after this event.
    m.lucky = false;
    m.duck = false;
    m.current = r.item.levelAfter;
    m.failstacks = r.failstacksAfter;
    m.destroyed = r.item.destroyed;
    m.maxed = !m.destroyed && m.current >= 15;
    m.quote = null;
    this.lastResult = this.resultText(p);
    this.clearFx(!!skipped);
    this.busy = false;
    this.pending = null;
    this.refresh();
    this.game.events.emit('alchemy:roll-end', { outcome: p.outcome, target: p.target, text: this.lastResult, result: r });
  }

  resultText(p) {
    const name = this.model.itemName;
    switch (p.outcome) {
      case 'success': return `Success: ${name} is now +${p.target}.`;
      case 'keep': return `Failed: ${name} kept its level (+${p.from}). The materials are gone.`;
      case 'reset': return `Failed: ${name} reset from +${p.from} to +0.`;
      case 'destroy': return `Destroyed: ${name} +${p.from} shattered. The slot is empty.`;
      case 'duck': return `Saved: the Rubber Duck took the hit. ${name} stays +${p.from}. The duck is gone.`;
      default: return '';
    }
  }

  // ------------------------------------------------------------- helpers

  wait(ms) {
    const tk = this.token;
    return new Promise((res, rej) => {
      this.time.delayedCall(Math.max(0, ms), () => (tk === this.token ? res() : rej(CANCEL)));
    });
  }

  tween(cfg) {
    const tk = this.token;
    return new Promise((res, rej) => {
      this.tweens.add({ ...cfg, onComplete: () => (tk === this.token ? res() : rej(CANCEL)) });
    });
  }

  track(obj) { this.fx.push(obj); return obj; }

  clearFx(skipped) {
    this.fx.forEach((o) => { if (o && o.destroy) o.destroy(); });
    this.fx = [];
    this.shards.forEach((sh) => { this.tweens.killTweensOf(sh.img); sh.img.destroy(); if (this.textures.exists(sh.key)) this.textures.remove(sh.key); });
    this.shards = [];
    this.buildup = null;
    // Loops always stop here; one-shot tails only stop when the roll was skipped.
    this.rollSounds.forEach((s) => {
      if (s.loop || (skipped && s.isPlaying)) { try { s.stop(); s.destroy(); } catch (e) { /* already gone */ } }
    });
    this.rollSounds = this.rollSounds.filter((s) => s.isPlaying);
    this.dark.setAlpha(0);
    this.vig.setAlpha(0);
    this.flashRect.setAlpha(0);
    this.banner.setAlpha(0);
    this.bannerSub.setAlpha(0);
    this.game.events.emit('alchemy:dark', { alpha: 0, ms: 250 });
  }

  sfx(key, opts) {
    if (!key || key === 'none' || !this.cache.audio.exists(key)) return null;
    const o = opts || {};
    const snd = this.sound.add(key, { volume: o.volume == null ? 1 : o.volume, rate: o.rate || 1, loop: !!o.loop });
    snd.play();
    this.rollSounds.push(snd);
    if (!o.loop) snd.once('complete', () => { this.rollSounds = this.rollSounds.filter((x) => x !== snd); snd.destroy(); });
    return snd;
  }

  darken(alpha, ms) {
    const a = Math.min(0.97, alpha);
    // Same strength as the page overlay (main.js), so the canvas edge does not show.
    this.tweens.add({ targets: this.dark, alpha: a * 0.9, duration: ms, ease: 'Sine.easeOut' });
    this.tweens.add({ targets: this.vig, alpha: Math.min(1, a), duration: ms, ease: 'Sine.easeOut' });
    if (T().darkScope === 'page') this.game.events.emit('alchemy:dark', { alpha: a, ms });
  }

  undarken(ms) {
    this.tweens.add({ targets: [this.dark, this.vig], alpha: 0, duration: ms, ease: 'Sine.easeInOut' });
    this.game.events.emit('alchemy:dark', { alpha: 0, ms });
  }

  showBanner(text, color, sub, rm) {
    this.banner.setText(text).setColor(color).setAlpha(0).setY(rm ? 128 : 140).setScale(rm ? 1 : 1.15);
    this.bannerSub.setText(sub).setAlpha(0);
    this.tweens.add({ targets: this.banner, alpha: 1, y: 128, scale: 1, duration: rm ? T().bannerInReducedMs : T().bannerInMs, ease: 'Back.easeOut' });
    this.tweens.add({ targets: this.bannerSub, alpha: 1, duration: 500, delay: 150 });
  }

  greyItem(g) {
    const tint = lerpColor(0xffffff, 0x5d5a6e, clamp01(g));
    this.item.setTint(tint);
    return tint;
  }

  // ------------------------------------------------------------ the roll

  async playRoll() {
    const p = this.pending, rm = this.reducedMotion(), t = T();
    this.banner.setAlpha(0); this.bannerSub.setAlpha(0);
    this.sfx('select_002', { volume: 0.7 });
    if (p.quick) {
      await this.playQuick(p, rm);
      await this.wait(t.quickResultHoldMs);
      await this.tween({ targets: [this.banner, this.bannerSub], alpha: 0, duration: 300 });
      return;
    }
    await this.absorb(p, rm);
    await this.buildupPhase(p, rm);
    await this.hitch(p, rm);
    let dark = false;
    if (p.outcome === 'success') await this.revealSuccess(p, rm);
    else if (p.outcome === 'destroy') { await this.revealDestroy(p, rm); dark = true; }
    else if (p.outcome === 'duck') { await this.revealDuck(p, rm); dark = true; }
    else { await this.revealFailure(p, rm); dark = true; }
    const hold = dark ? Math.max(t.resultHoldMs, t.darkHoldMs * (0.7 + 0.3 * p.scale)) : t.resultHoldMs;
    await this.wait(hold);
    const out = dark ? t.darkOutMs : 400;
    if (dark) this.undarken(out);
    this.tweens.add({ targets: [this.halo, this.shimmer, this.whiteCopy, this.purpleCopy], alpha: 0, duration: out });
    await this.tween({ targets: [this.banner, this.bannerSub], alpha: 0, duration: out });
  }

  async absorb(p, rm) {
    const ms = T().absorbMs;
    const names = ['beans'].concat(p.lucky ? ['lucky'] : []);
    names.forEach((n, i) => {
      const icon = this.slotIcons[n];
      const fly = this.track(this.add.image(icon.x, icon.y, icon.texture.key).setScale(icon.scaleX).setDepth(14));
      icon.setAlpha(0.15);
      if (rm) {
        this.tweens.add({ targets: fly, alpha: 0, duration: ms });
      } else {
        this.tweens.add({ targets: fly, x: IX, y: IY, scale: 0.25, alpha: 0.2, duration: ms, delay: i * 80, ease: 'Cubic.easeIn' });
      }
    });
    if (ms > 0) await this.wait(ms + (rm ? 0 : (names.length - 1) * 80));
    if (!rm && ms > 0) this.sfx('click_003', { volume: 0.6 });
  }

  async buildupPhase(p, rm) {
    const t = T();
    let dur = window.RollTuning.blend(t.buildupMsAtPlus1, t.buildupMsAtPlus15, p.s);
    if (rm) dur *= t.reducedBuildupScale;
    const color = window.RollTuning.color('buildupGlowColor');
    this.glowOwner = 'roll';
    this.tierSparkles.emitting = false;
    this.tweens.add({ targets: this.tierHalo, alpha: 0, duration: Math.min(600, dur / 3) });
    this.halo.setTint(color).setAlpha(0).setScale(0.5);
    this.shimmer.setTintFill(color).setAlpha(0);
    if (this.glow) { this.glow.color = color; }
    const snd = this.sfx(t.sfxBuildup, { loop: true, volume: 0.25, rate: t.buildupPitchStart });
    if (snd) this.tweens.add({ targets: snd, volume: 0.95, rate: t.buildupPitchEnd, duration: dur, ease: 'Quad.easeIn' });
    let emitter = null;
    if (!rm && t.buildupMotes > 0) {
      emitter = this.track(this.add.particles(IX, IY, 'star_06', {
        emitZone: { type: 'random', source: { getRandomPoint: (pt) => { const a = Math.random() * Math.PI * 2, r = rand(200, 250); pt.x = Math.cos(a) * r; pt.y = Math.sin(a) * r * 0.8; return pt; } } },
        moveToX: 0, moveToY: 0, lifespan: 700, scale: { start: 0.09, end: 0.02 }, alpha: { start: 0.15, end: 1 },
        tint: color, blendMode: 'ADD', frequency: 200, quantity: 1,
      }).setDepth(13));
    }
    this.buildup = { t0: this.time.now, dur, s: p.s, phase: 0, emitter, rm, snd };
    await this.wait(dur);
  }

  async hitch(p, rm) {
    const t = T(), b = this.buildup;
    if (b) {
      if (b.emitter) b.emitter.stop();
      if (b.snd) {
        const snd = b.snd;
        this.tweens.add({ targets: snd, volume: 0, duration: 90, onComplete: () => snd.stop() });
      }
    }
    this.buildup = null;
    this.placeItem(0, 0);
    const ms = t.hitchMs;
    if (ms <= 0) return;
    this.tweens.add({ targets: this.halo, scale: rm ? this.halo.scale : 0.42, alpha: 0.95, duration: ms, ease: 'Cubic.easeOut' });
    this.tweens.add({ targets: this.shimmer, alpha: 0.7, duration: ms });
    await this.wait(ms);
  }

  async revealSuccess(p, rm) {
    const t = T(), seal = window.RollTuning.color('sealColor');
    // 1. The glow sweeps across the item from left to right (D201).
    this.sfx(t.sfxSweep);
    const w = this.item.displayWidth, h = this.item.displayHeight;
    this.band.setTint(window.RollTuning.color('sweepColor')).setAngle(t.sweepAngle)
      .setDisplaySize(110 * (0.8 + 0.2 * p.scale), Math.max(h, w) * 1.6).setAlpha(1).setPosition(IX - w / 2 - 90, IY);
    this.tweens.add({ targets: this.shimmer, alpha: 0.2, duration: t.sweepMs });
    this.tweens.add({ targets: this.halo, alpha: 0.35, scale: 0.7, duration: t.sweepMs });
    await this.tween({ targets: this.band, x: IX + w / 2 + 90, duration: t.sweepMs, ease: 'Sine.easeInOut' });
    this.band.setAlpha(0);

    // 2. A bright effect converges onto the item.
    if (!rm) {
      const n = Math.round((10 + 8 * p.scale) * t.sealSparkles);
      const r = 240 * (0.85 + 0.15 * p.scale);
      for (let i = 0; i < n; i++) {
        const a = (i / n) * Math.PI * 2 + rand(-0.15, 0.15);
        const st = this.track(this.add.image(IX + Math.cos(a) * r, IY + Math.sin(a) * r * 0.8, i % 2 ? 'star_04' : 'flare_01')
          .setTint(seal).setBlendMode(Phaser.BlendModes.ADD).setScale(0.16).setAlpha(0).setDepth(13));
        this.tweens.add({ targets: st, alpha: 1, duration: 120 });
        this.tweens.add({ targets: st, x: IX, y: IY, scale: 0.04, angle: 200, duration: t.convergeMs, ease: 'Cubic.easeIn' });
      }
      const ring = this.track(this.add.image(IX, IY, 'circle_05').setTint(seal).setBlendMode(Phaser.BlendModes.ADD)
        .setScale(1.5 * (0.8 + 0.2 * p.scale)).setAlpha(0).setDepth(13));
      this.tweens.add({ targets: ring, scale: 0.12, alpha: 0.9, duration: t.convergeMs, ease: 'Cubic.easeIn' });
      this.tweens.add({ targets: this.halo, alpha: 0.8, scale: 0.35, duration: t.convergeMs, ease: 'Cubic.easeIn' });
      this.halo.setTint(seal);
      await this.wait(t.convergeMs);
      ring.setAlpha(0);
    } else {
      this.halo.setTint(seal);
      await this.tween({ targets: this.halo, alpha: 0.6, scale: 0.7, duration: 400 });
    }

    // 3. The seal: flash, shockwave, burst, and the new level stamped in.
    this.sfx(t.sfxSeal);
    if (p.target >= 10) this.sfx(t.sfxJingle, { volume: 0.9 }); else this.sfx(t.sfxChime);
    this.whiteCopy.setTintFill(0xffffff).setAlpha(rm ? 0.6 : 1);
    this.tweens.add({ targets: this.whiteCopy, alpha: 0, duration: rm ? 900 : 600, ease: 'Quad.easeOut' });
    this.flashRect.setFillStyle(seal, 1).setAlpha(t.sealFlash * window.RollTuning.blend(0.4, 1, p.s) * (rm ? 0.5 : 1));
    this.tweens.add({ targets: this.flashRect, alpha: 0, duration: (rm ? 800 : 450) * (0.8 + 0.2 * p.scale), ease: 'Quad.easeOut' });
    this.tweens.add({ targets: this.halo, alpha: 0, scale: 1.3, duration: 900, ease: 'Quad.easeOut' });
    if (!rm) {
      const shock = this.track(this.add.image(IX, IY, 'circle_05').setTint(seal).setBlendMode(Phaser.BlendModes.ADD)
        .setScale(0.2).setAlpha(0.95).setDepth(13));
      this.tweens.add({ targets: shock, scale: 1.4 * p.scale, alpha: 0, duration: 700, ease: 'Cubic.easeOut' });
      const burst = this.track(this.add.particles(IX, IY, 'star_04', {
        speed: { min: 120, max: 420 * p.scale }, lifespan: { min: 500, max: 1100 }, scale: { start: 0.12, end: 0 },
        alpha: { start: 1, end: 0 }, tint: [seal, 0xffffff], blendMode: 'ADD', gravityY: 120, emitting: false,
      }).setDepth(13));
      burst.explode(Math.max(1, Math.round(24 * p.scale * t.sealSparkles)));
      const emblem = this.track(this.add.image(IX, IY, 'magic_02').setTint(seal).setBlendMode(Phaser.BlendModes.ADD)
        .setScale(1.3).setAlpha(0).setDepth(13));
      this.tweens.add({ targets: emblem, scale: 0.55, alpha: 0.9, angle: 90, duration: 350, ease: 'Cubic.easeIn',
        onComplete: () => this.tweens.add({ targets: emblem, alpha: 0, duration: 500 }) });
      if (t.sealShake > 0) this.cameras.main.shake(260, t.sealShake * p.s);
    }
    const tierUp = tierFor(p.target) > tierFor(p.from);
    this.visualLevel = p.target;
    this.glowOwner = 'idle';
    this.idleBloom = tierUp ? { t0: this.time.now, ms: 1100 } : null;
    this.curText.setText(`+${p.target}`).setColor(hex(seal));
    this.itemName.setText(`${this.model.itemName} +${p.target}`);
    if (rm) {
      this.curText.setAlpha(0);
      this.tweens.add({ targets: this.curText, alpha: 1, duration: 500 });
    } else {
      this.curText.setScale(2.4);
      this.tweens.add({ targets: this.curText, scale: 1, duration: 520, ease: 'Back.easeOut' });
    }
    this.tgtText.setAlpha(0.3);
    this.showBanner('SUCCESS', hex(seal), `${this.model.itemName} is now +${p.target}` + (tierUp ? '  \u00b7  new glow tier' : ''), rm);
    await this.wait(t.successSettleMs);
  }

  async choke(p, rm) {
    const t = T(), dust = window.RollTuning.color('dustColor');
    const startHalo = this.halo.alpha, startShim = this.shimmer.alpha;
    const startGlow = this.glow ? this.glow.outerStrength : 0;
    const base = window.RollTuning.color('buildupGlowColor');
    await this.tween({
      targets: { v: 1 }, v: 0, duration: t.chokeMs, ease: 'Quad.easeIn',
      onUpdate: (tw, obj) => {
        const f = rm ? obj.v : obj.v * (Math.random() < 0.35 ? 0.2 : 1);
        this.halo.setAlpha(startHalo * f).setTint(lerpColor(base, dust, 1 - obj.v));
        this.shimmer.setAlpha(startShim * f);
        if (this.glow) this.glow.outerStrength = startGlow * f;
      },
    });
    if (this.glow) { this.glow.outerStrength = 0; this.glow.innerStrength = 0; }
  }

  dustPuff(p, rm, mult) {
    const t = T(), dust = window.RollTuning.color('dustColor');
    if (rm) {
      const haze = this.track(this.add.image(IX, IY, 'smoke_04').setTint(dust).setAlpha(0).setScale(0.75).setDepth(13));
      this.tweens.add({ targets: haze, alpha: 0.75 * Math.min(1, mult), duration: 350, yoyo: true, hold: t.dustMs * 0.4 });
      return;
    }
    const n = Math.max(1, Math.round(18 * p.scale * t.dustAmount * mult));
    const tints = [dust, lerpColor(dust, 0x000000, 0.35), lerpColor(dust, 0xffffff, 0.25)];
    ['smoke_04', 'smoke_08'].forEach((tex) => {
      const em = this.track(this.add.particles(IX, IY, tex, {
        speed: { min: 30, max: 140 * p.scale }, angle: { min: 0, max: 360 },
        scale: { start: 0.12, end: 0.45 * (0.8 + 0.2 * p.scale) }, alpha: { start: 0.85, end: 0 },
        rotate: { min: -120, max: 120 }, lifespan: { min: t.dustMs * 0.6, max: t.dustMs },
        tint: tints, gravityY: -20, emitting: false,
      }).setDepth(13));
      em.explode(Math.ceil(n / 2));
    });
    const specks = this.track(this.add.particles(IX, IY, 'dirt_02', {
      speed: { min: 40, max: 160 }, angle: { min: 180, max: 360 }, scale: { start: 0.05, end: 0.02 },
      alpha: { start: 0.9, end: 0 }, lifespan: t.dustMs * 0.8, tint: tints, gravityY: 260, emitting: false,
    }).setDepth(13));
    specks.explode(Math.ceil(n / 2));
  }

  hitItem(p, rm, grey) {
    const t = T(), dust = window.RollTuning.color('dustColor');
    this.purpleCopy.setTintFill(dust).setAlpha(0.75);
    this.tweens.add({ targets: this.purpleCopy, alpha: 0, duration: 700 });
    this.tweens.addCounter({ from: 0, to: grey, duration: 600, onUpdate: (tw) => this.greyItem(tw.getValue()) });
    if (!rm) {
      this.tweens.add({ targets: [this.item, this.whiteCopy, this.purpleCopy, this.maskSrc], y: IY + 6, duration: 500, ease: 'Quad.easeOut' });
    }
  }

  async revealFailure(p, rm) {
    const t = T();
    await this.choke(p, rm);
    this.sfx(t.sfxFailure);
    this.sfx(t.sfxDust, { volume: 0.8 });
    this.dustPuff(p, rm, 1);
    this.darken(window.RollTuning.blend(t.darkAlphaAtPlus1, t.darkAlphaAtPlus15, p.s), t.darkInMs);
    this.hitItem(p, rm, t.degradeGrey);
    this.tgtText.setAlpha(0.3);
    if (p.outcome === 'reset') {
      this.showBanner('FAILED', '#c9a6f0', `Reset from +${p.from} to +0`, rm);
      await this.wait(t.resetPauseMs);
      this.curText.setColor('#b9a3d6');
      if (rm) {
        this.visualLevel = 0;
        this.curText.setText('+0');
      } else {
        for (let lvl = p.from - 1; lvl >= 0; lvl--) {
          await this.wait(t.resetTickMs);
          this.visualLevel = lvl;
          this.curText.setText(`+${lvl}`);
          this.sfx(t.sfxResetTick, { volume: 0.7, rate: 0.7 + 0.05 * lvl });
        }
      }
    } else {
      this.showBanner('FAILED', '#c9a6f0', `${this.model.itemName} kept its level (+${p.from}). Materials lost.`, rm);
      this.curText.setColor('#b9a3d6');
      if (!rm) await this.tween({ targets: this.curText, x: 458, duration: 60, yoyo: true, repeat: 3 });
    }
    await this.wait(t.failureSettleMs);
  }

  buildCracks(stages) {
    const cx = IX + rand(-40, 40), cy = IY + rand(-25, 10);
    const mains = [];
    const nMain = 5;
    for (let i = 0; i < nMain; i++) {
      let a = (i / nMain) * Math.PI * 2 + rand(-0.3, 0.3);
      const pts = [{ x: cx, y: cy }];
      let x = cx, y = cy, len = 0;
      const L = rand(120, 210);
      while (len < L) {
        const step = rand(12, 24);
        a += rand(-0.5, 0.5);
        x += Math.cos(a) * step; y += Math.sin(a) * step * 0.7;
        len += step;
        pts.push({ x, y });
      }
      mains.push(pts);
    }
    const branches = [];
    mains.forEach((pts) => {
      for (let k = 0; k < 2; k++) {
        const at = Math.floor(rand(1, pts.length - 1));
        let a = rand(0, Math.PI * 2), x = pts[at].x, y = pts[at].y;
        const b = [{ x, y }];
        for (let j = 0; j < 4; j++) { a += rand(-0.6, 0.6); x += Math.cos(a) * rand(8, 16); y += Math.sin(a) * rand(8, 16) * 0.7; b.push({ x, y }); }
        branches.push({ frac: at / pts.length, pts: b });
      }
    });
    return { cx, cy, mains, branches, stages };
  }

  drawCracks(c, upTo) {
    const g = this.cracks;
    g.clear();
    const frac = upTo / c.stages;
    const lines = [];
    c.mains.forEach((pts) => lines.push(pts.slice(0, Math.max(2, Math.ceil(pts.length * frac)))));
    c.branches.forEach((b) => { if (b.frac <= frac) lines.push(b.pts); });
    g.lineStyle(4, 0x1b1024, 0.95);
    lines.forEach((l) => g.strokePoints(l, false));
    g.lineStyle(1.5, 0xd9b8ff, 0.85);
    lines.forEach((l) => g.strokePoints(l.map((q) => ({ x: q.x - 1, y: q.y - 1 })), false));
  }

  // still: the pieces are left to a tween (reduced motion) instead of flying in update().
  makeShards(c, tint, still) {
    const key = this.model.itemArt;
    const src = this.textures.get(key).getSourceImage();
    const w = src.width, h = src.height, sc = this.itemScale;
    const left = IX - (w * sc) / 2, top = IY + 6 - (h * sc) / 2;
    const ic = { x: (c.cx - left) / sc, y: (c.cy - top) / sc };
    const n = Math.max(3, Math.ceil(T().shardCount / 2));
    const R = Math.hypot(w, h) * 1.2;
    const angles = [], rIn = [];
    for (let i = 0; i < n; i++) { angles.push((i / n) * Math.PI * 2 + rand(-0.2, 0.2)); rIn.push(Math.min(w, h) * rand(0.3, 0.55)); }
    const at = (i, r) => ({ x: ic.x + Math.cos(angles[i % n]) * r, y: ic.y + Math.sin(angles[i % n]) * r });
    const polys = [];
    for (let i = 0; i < n; i++) {
      const j = (i + 1) % n;
      polys.push([ic, at(i, rIn[i]), at(j, rIn[j])]);
      polys.push([at(i, rIn[i]), at(i, R), at(j, R), at(j, rIn[j])]);
    }
    const tk = this.token;
    polys.forEach((poly, idx) => {
      const k = `shard_${tk}_${idx}`;
      if (this.textures.exists(k)) this.textures.remove(k);
      const ct = this.textures.createCanvas(k, w, h);
      const ctx = ct.getContext();
      ctx.save();
      ctx.beginPath();
      poly.forEach((q, qi) => (qi ? ctx.lineTo(q.x, q.y) : ctx.moveTo(q.x, q.y)));
      ctx.closePath();
      ctx.clip();
      ctx.drawImage(src, 0, 0);
      ctx.restore();
      ct.refresh();
      let mx = 0, my = 0;
      poly.forEach((q) => { mx += Math.max(0, Math.min(w, q.x)); my += Math.max(0, Math.min(h, q.y)); });
      mx /= poly.length; my /= poly.length;
      const img = this.add.image(left + mx * sc, top + my * sc, k).setOrigin(mx / w, my / h).setScale(sc).setDepth(11).setTint(tint);
      const dx = mx - ic.x, dy = my - ic.y, d = Math.hypot(dx, dy) || 1;
      const sp = rand(120, 380) * (0.7 + 0.3 * this.pending.scale);
      this.shards.push({ img, key: k, vx: (dx / d) * sp, vy: (dy / d) * sp - 160, vr: rand(-6, 6), t0: this.time.now, dx: dx / d, dy: dy / d, still: !!still });
    });
  }

  async revealDestroy(p, rm) {
    const t = T();
    await this.choke(p, rm);
    this.sfx(t.sfxFailure);
    this.sfx(t.sfxDust, { volume: 0.8 });
    this.dustPuff(p, rm, 1.3);
    this.darken(window.RollTuning.blend(t.darkAlphaAtPlus1, t.darkAlphaAtPlus15, p.s) + 0.1, t.darkInMs);
    const grey = Math.min(1, t.degradeGrey + 0.15);
    this.hitItem(p, rm, grey);
    this.tgtText.setAlpha(0.3);
    this.curText.setColor('#b9a3d6');
    await this.wait(t.crackDelayMs);

    // Cracks spread in stages, then the item shatters (Req 28.6).
    const stages = Math.max(1, Math.round(t.crackStages));
    const c = this.buildCracks(stages);
    if (rm) {
      this.drawCracks(c, stages);
      this.sfx(t.sfxCrack);
      await this.wait(t.crackStageMs);
    } else {
      for (let i = 1; i <= stages; i++) {
        this.drawCracks(c, i);
        this.sfx(t.sfxCrack, { rate: 1 + 0.08 * i });
        this.tweens.add({ targets: { v: 0 }, v: 1, duration: 140,
          onUpdate: () => this.placeItem(rand(-4, 4) * (i / stages), 6 + rand(-2, 2) * (i / stages)),
          onComplete: () => this.placeItem(0, 6) });
        if (i > 1) this.dustPuff(p, rm, 0.25);
        await this.wait(t.crackStageMs);
      }
    }
    // The destruction keeps its own sound in both variants; only the motion differs (Req 28.6).
    this.sfx(t.sfxShatter);
    this.sfx(t.sfxFailure, { rate: 0.8, volume: 0.9 });
    if (rm) {
      // Gentler shatter: the pieces part a few pixels and fade, with no flight, spin or shake.
      const tint = this.greyItem(grey);
      this.makeShards(c, tint, true);
      this.item.setVisible(false);
      this.cracks.clear();
      this.shards.forEach((sh) => this.tweens.add({
        targets: sh.img, x: sh.img.x + sh.dx * 10, y: sh.img.y + sh.dy * 10, alpha: 0, duration: 900, ease: 'Sine.easeOut',
      }));
      await this.wait(700);
    } else {
      const tint = this.greyItem(grey);
      this.makeShards(c, tint);
      this.item.setVisible(false);
      this.cracks.clear();
      this.dustPuff(p, rm, 0.8);
      const sparks = this.track(this.add.particles(c.cx, c.cy, 'spark_05', {
        speed: { min: 150, max: 450 }, lifespan: 600, scale: { start: 0.12, end: 0 }, alpha: { start: 1, end: 0 },
        tint: [0xe8d6ff, window.RollTuning.color('dustColor')], blendMode: 'ADD', emitting: false,
      }).setDepth(13));
      sparks.explode(18);
      if (t.shatterShake > 0) this.cameras.main.shake(420, t.shatterShake * (0.4 + 0.6 * p.s));
    }
    this.visualLevel = null;
    this.curText.setText('\u2014');
    this.emptyText.setVisible(true).setAlpha(0);
    this.tweens.add({ targets: this.emptyText, alpha: 1, duration: 800, delay: rm ? 0 : t.shatterMs * 0.5 });
    this.showBanner('DESTROYED', '#ff7b8f', `${this.model.itemName} +${p.from} shattered`, rm);
    await this.wait(rm ? 400 : t.shatterMs);
  }

  async revealDuck(p, rm) {
    const t = T(), dust = window.RollTuning.color('dustColor');
    await this.choke(p, rm);
    // The duck leaves its slot and throws itself in front of the item (Req 28.7).
    const icon = this.slotIcons.duck;
    icon.setAlpha(0.15);
    const duck = this.track(this.add.image(icon.x, icon.y, 'mat_duck').setScale(icon.scaleX).setDepth(14));
    const end = { x: IX, y: IY + 30 };
    if (rm) {
      duck.setPosition(end.x, end.y).setScale(1.05).setAlpha(0);
      await this.tween({ targets: duck, alpha: 1, duration: t.duckFlyMs });
    } else {
      const start = { x: duck.x, y: duck.y }, ctrl = { x: (start.x + end.x) / 2 + 60, y: start.y - 260 };
      await this.tween({
        targets: { v: 0 }, v: 1, duration: t.duckFlyMs, ease: 'Sine.easeInOut',
        onUpdate: (tw, o) => {
          const u = o.v, a = (1 - u) * (1 - u), b = 2 * (1 - u) * u, cc = u * u;
          duck.setPosition(a * start.x + b * ctrl.x + cc * end.x, a * start.y + b * ctrl.y + cc * end.y)
            .setScale(0.55 + 0.5 * u).setAngle(-20 * Math.sin(u * Math.PI));
        },
      });
    }
    // The hit lands on the duck, not the item.
    this.sfx(t.sfxFailure, { volume: 0.7 });
    this.sfx(t.sfxDuck);
    this.darken(window.RollTuning.blend(t.darkAlphaAtPlus1, t.darkAlphaAtPlus15, p.s) * t.duckDarkFactor, t.darkInMs);
    this.shimmer.setTintFill(0xffd43b).setAlpha(0.45);
    this.tweens.add({ targets: this.shimmer, alpha: 0, duration: 700 });
    duck.setTint(lerpColor(0xffffff, dust, 0.55));
    if (rm) {
      this.dustPuff(p, rm, 0.6);
    } else {
      const suck = this.track(this.add.particles(IX, IY, 'smoke_04', {
        emitZone: { type: 'random', source: new Phaser.Geom.Circle(0, 0, 170) }, moveToX: 0, moveToY: 30,
        lifespan: 420, scale: { start: 0.22, end: 0.05 }, alpha: { start: 0.85, end: 0.3 },
        tint: [dust, lerpColor(dust, 0x000000, 0.3)], frequency: 18, quantity: 2,
      }).setDepth(13));
      this.time.delayedCall(t.duckHoldMs * 0.6, () => suck.stop());
      this.tweens.add({ targets: duck, scaleY: 0.78, scaleX: 1.3, duration: 110, yoyo: true, repeat: 2 });
      this.tweens.add({ targets: duck, x: end.x + 6, duration: 50, yoyo: true, repeat: 5 });
    }
    await this.wait(t.duckHoldMs);
    // The duck is spent: it pops, and the player sees what the save cost.
    this.sfx(t.sfxDuckPop);
    if (!rm) {
      const feathers = this.track(this.add.particles(duck.x, duck.y, 'star_04', {
        speed: { min: 80, max: 260 }, lifespan: 700, scale: { start: 0.08, end: 0 }, alpha: { start: 1, end: 0 },
        tint: [0xffd43b, 0xffe680], gravityY: 200, emitting: false,
      }).setDepth(14));
      feathers.explode(14);
    }
    this.tweens.add({ targets: duck, scale: rm ? duck.scale : 0, alpha: 0, duration: rm ? 500 : 250, ease: 'Back.easeIn' });
    const cost = this.track(this.add.text(end.x, end.y - 40, '\u22121 Rubber Duck', {
      fontFamily: 'system-ui, sans-serif', fontSize: '20px', color: '#ffd43b', fontStyle: 'bold', stroke: '#0d1017', strokeThickness: 4,
    }).setOrigin(0.5).setDepth(25));
    this.tweens.add({ targets: cost, y: end.y - (rm ? 40 : 100), alpha: { from: 1, to: 0 }, duration: 1800, delay: 400 });
    this.tgtText.setAlpha(0.3);
    this.showBanner('SAVED', '#ffd43b', `The Rubber Duck took the hit. +${p.from} kept, duck spent.`, rm);
    await this.wait(T().duckSettleMs);
  }

  async playQuick(p, rm) {
    const t = T(), total = t.quickRollMs, color = window.RollTuning.color('buildupGlowColor');
    this.slotIcons.beans.setAlpha(0.15);
    if (p.lucky) this.slotIcons.lucky.setAlpha(0.15);
    this.glowOwner = 'roll';
    this.halo.setTint(color).setAlpha(0).setScale(0.6);
    this.shimmer.setTintFill(color).setAlpha(0);
    this.tweens.add({ targets: this.halo, alpha: 0.7, duration: total * 0.45 });
    await this.tween({ targets: this.shimmer, alpha: 0.5, duration: total * 0.45 });
    if (p.outcome === 'success') {
      const seal = window.RollTuning.color('sealColor');
      this.sfx(t.sfxQuickSuccess);
      this.whiteCopy.setTintFill(0xffffff).setAlpha(0.8);
      this.tweens.add({ targets: this.whiteCopy, alpha: 0, duration: 300 });
      this.visualLevel = p.target;
      this.curText.setText(`+${p.target}`).setColor(hex(seal));
      if (!rm) {
        this.curText.setScale(1.5);
        this.tweens.add({ targets: this.curText, scale: 1, duration: 300, ease: 'Back.easeOut' });
        const burst = this.track(this.add.particles(IX, IY, 'star_04', {
          speed: { min: 80, max: 220 }, lifespan: 500, scale: { start: 0.08, end: 0 }, alpha: { start: 1, end: 0 },
          tint: seal, blendMode: 'ADD', emitting: false,
        }).setDepth(13));
        burst.explode(8);
      }
      this.showBanner('SUCCESS', hex(seal), `Quick roll: now +${p.target}`, rm);
    } else {
      this.sfx(t.sfxQuickFail);
      this.dustPuff(p, rm, 0.3);
      this.curText.setColor('#b9a3d6');
      if (!rm) this.tweens.add({ targets: this.curText, x: 458, duration: 50, yoyo: true, repeat: 2 });
      this.showBanner('FAILED', '#c9a6f0', `Quick roll: kept +${p.from}. Materials lost.`, rm);
    }
    this.tgtText.setAlpha(0.3);
    this.tweens.add({ targets: [this.halo, this.shimmer], alpha: 0, duration: total * 0.5 });
    await this.wait(total * 0.55);
  }

  // ------------------------------------------------------------ per frame

  update(time, delta) {
    const t = T();
    this.sound.volume = t.masterVolume;
    const b = this.buildup;
    if (b) {
      const pr = clamp01((time - b.t0) / b.dur);
      const hz = b.rm ? 0.8 : window.RollTuning.blend(t.buildupPulseStartHz, t.buildupPulseEndHz, pr * pr);
      b.phase += (delta / 1000) * hz * Math.PI * 2;
      const pulse = 0.5 + 0.5 * Math.sin(b.phase);
      const k = 0.6 + 0.4 * b.s;
      this.halo.setAlpha((0.1 + 0.7 * pr) * (0.7 + 0.3 * pulse) * k)
        .setScale((0.55 + 0.4 * pr + (b.rm ? 0 : 0.08 * pulse)) * (1 + 0.3 * b.s));
      this.shimmer.setAlpha(0.55 * pr * (0.35 + 0.65 * (b.rm ? 0.6 : pulse)));
      if (this.glow) {
        this.glow.outerStrength = t.buildupGlowMax * pr * (0.7 + 0.3 * pulse) * k;
        this.glow.innerStrength = 1.5 * pr * pulse;
      }
      if (!b.rm && pr > 0.6 && t.buildupShakePx > 0) {
        const amp = t.buildupShakePx * (0.3 + 0.7 * b.s) * ((pr - 0.6) / 0.4);
        this.placeItem(rand(-amp, amp), rand(-amp, amp));
      }
      if (b.emitter) b.emitter.frequency = window.RollTuning.blend(220, 30, pr) / Math.max(0.1, t.buildupMotes);
    } else if (this.glowOwner === 'idle') {
      this.updateTierGlow(time);
    }
    if (this.shards.length) {
      const dt = delta / 1000, life = Math.max(1, t.shatterMs);
      this.shards.forEach((sh) => {
        if (sh.still) return;
        sh.vy += 900 * dt;
        sh.img.x += sh.vx * dt; sh.img.y += sh.vy * dt; sh.img.rotation += sh.vr * dt;
        const age = (time - sh.t0) / life;
        sh.img.setAlpha(age < 0.4 ? 1 : clamp01(1 - (age - 0.4) / 0.6));
      });
    }
  }

  updateTierGlow(time) {
    const t = T();
    const tier = this.visualLevel == null ? 0 : tierFor(this.visualLevel);
    const cols = [0xffffff, window.RollTuning.color('tier1Color'), window.RollTuning.color('tier2Color'),
      window.RollTuning.color('tier3Color'), window.RollTuning.color('tier4Color')];
    let color = cols[tier];
    if (tier === 4) {
      const cyc = [cols[4], cols[1], cols[2], cols[3]];
      const u = (time / 1400) % cyc.length, i = Math.floor(u);
      color = lerpColor(cyc[i], cyc[(i + 1) % cyc.length], u - i);
      color = lerpColor(color, cols[4], 0.35);
    }
    const strength = [0, 2.5, 3.5, 4.5, 5.5][tier] * t.tierGlowStrength;
    const haloA = [0, 0.22, 0.35, 0.5, 0.65][tier] * Math.min(1.5, t.tierGlowStrength);
    const breathe = 0.85 + 0.15 * Math.sin(time / 600);
    let bloom = 0;
    if (this.idleBloom) {
      const u = (time - this.idleBloom.t0) / this.idleBloom.ms;
      if (u >= 1) this.idleBloom = null; else bloom = 1 - u;
    }
    if (this.glow) {
      this.glow.color = color;
      this.glow.outerStrength = strength * breathe + bloom * 6;
      this.glow.innerStrength = tier >= 3 ? 0.6 * breathe : 0;
    }
    this.tierHalo.setTint(color).setAlpha(Math.min(1, haloA * breathe + bloom * 0.8)).setScale(0.95 + bloom * 0.5);
    const sparkle = tier >= 3 && !this.busy;
    if (sparkle) {
      this.tierSparkles.frequency = tier === 4 ? 90 : 220;
      if (this.tierSparkles.setParticleTint) this.tierSparkles.setParticleTint(color);
    }
    if (this.tierSparkles.emitting !== sparkle) this.tierSparkles.emitting = sparkle;
  }
}

window.AlchemyScene = AlchemyScene;
