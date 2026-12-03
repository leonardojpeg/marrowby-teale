// Textures drawn in code, in Kenney's flat-shaded isometric style (D29):
// a mechanical keyboard (the +0 starter item, Req 10.7), the three material
// icons, and two helper gradients. Kenney's own keyboard and mug renders are
// only 41 and 64 px wide, too small for the item slot; they are offered as
// alternative item art in the panel so the author can compare.

window.RollArt = (function () {
  function ellipsePoints(cx, cy, rx, ry, rot, n) {
    const pts = [];
    const cr = Math.cos(rot), sr = Math.sin(rot);
    for (let i = 0; i < (n || 28); i++) {
      const t = (i / (n || 28)) * Math.PI * 2;
      const x = rx * Math.cos(t), y = ry * Math.sin(t);
      pts.push({ x: cx + x * cr - y * sr, y: cy + x * sr + y * cr });
    }
    return pts;
  }

  function keyboard(scene) {
    const W = 270, D = 100, H = 18, KH = 5;
    const ex = { x: 0.894, y: 0.447 }, ed = { x: -0.894, y: 0.447 };
    const O = { x: 100, y: 12 };
    const P = (u, v, lift) => ({
      x: O.x + u * W * ex.x + v * D * ed.x,
      y: O.y + u * W * ex.y + v * D * ed.y - (lift || 0),
    });
    const dn = (p) => ({ x: p.x, y: p.y + H });
    const g = scene.make.graphics({ x: 0, y: 0 }, false);

    const A = P(0, 0), B = P(1, 0), C = P(1, 1), Dd = P(0, 1);
    g.fillStyle(0x7d8494, 1); g.fillPoints([B, C, dn(C), dn(B)], true);    // end face (darkest)
    g.fillStyle(0xa9b0bd, 1); g.fillPoints([Dd, C, dn(C), dn(Dd)], true);  // front face
    g.fillStyle(0xdde1e8, 1); g.fillPoints([A, B, C, Dd], true);           // top
    g.fillStyle(0xc3c8d2, 1); g.fillPoints([P(0.03, 0.07), P(0.97, 0.07), P(0.97, 0.93), P(0.03, 0.93)], true);

    const rows = [
      [1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1],
      [1.5, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1.5],
      [1.75, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1.25],
      [2.25, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1.75],
      [1.25, 1.25, 1.25, 6.5, 1.25, 1.25, 1.25],
    ];
    const u0 = 0.05, uSpan = 0.9, unit = uSpan / 14, gapU = 0.009, gapV = 0.025;
    rows.forEach((row, r) => {
      const v0 = 0.11 + r * 0.16, v1 = v0 + 0.16 - gapV;
      let u = u0;
      row.forEach((wUnits, c) => {
        const a = u + gapU / 2, b = u + wUnits * unit - gapU / 2;
        let top = 0x4a5061, front = 0x353a47, end = 0x2a2e39;
        if (r === 0 && c === 0) { top = 0xf2994a; front = 0xc4742f; end = 0xa35f26; }     // Esc
        if (r === 2 && c === row.length - 1) { top = 0x5aa9e6; front = 0x3f86bd; end = 0x326c99; } // Enter
        g.fillStyle(front, 1); g.fillPoints([P(a, v1, KH), P(b, v1, KH), P(b, v1, 0), P(a, v1, 0)], true);
        g.fillStyle(end, 1); g.fillPoints([P(b, v0, KH), P(b, v1, KH), P(b, v1, 0), P(b, v0, 0)], true);
        g.fillStyle(top, 1); g.fillPoints([P(a, v0, KH), P(b, v0, KH), P(b, v1, KH), P(a, v1, KH)], true);
        u += wUnits * unit;
      });
    });
    g.generateTexture('item_keyboard', 352, 208);
    g.destroy();
  }

  function beans(scene) {
    const g = scene.make.graphics({ x: 0, y: 0 }, false);
    const bean = (cx, cy, rx, ry, rot) => {
      g.fillStyle(0x4a2f1b, 1); g.fillPoints(ellipsePoints(cx + 1, cy + 2, rx, ry, rot), true);
      g.fillStyle(0x7b4f2e, 1); g.fillPoints(ellipsePoints(cx, cy, rx, ry, rot), true);
      g.fillStyle(0x9a6740, 1); g.fillPoints(ellipsePoints(cx - 2, cy - 2, rx * 0.6, ry * 0.5, rot), true);
      const crease = [];
      for (let i = 0; i <= 10; i++) {
        const t = -1 + i / 5;
        const x = t * rx * 0.78, y = Math.sin(t * Math.PI) * ry * 0.2;
        crease.push({ x: cx + x * Math.cos(rot) - y * Math.sin(rot), y: cy + x * Math.sin(rot) + y * Math.cos(rot) });
      }
      g.lineStyle(3, 0x3b2414, 1); g.strokePoints(crease, false);
    };
    bean(22, 38, 14, 9, -0.5);
    bean(42, 42, 14, 9, 0.4);
    bean(32, 22, 14, 9, 0.1);
    g.generateTexture('mat_beans', 64, 64);
    g.destroy();
  }

  function lucky(scene) {
    const g = scene.make.graphics({ x: 0, y: 0 }, false);
    g.lineStyle(5, 0x2a8a4b, 1); g.lineBetween(32, 34, 44, 58);
    const leaves = [[32, 19], [45, 32], [32, 45], [19, 32]];
    g.fillStyle(0x2a8a4b, 1); leaves.forEach(([x, y]) => g.fillCircle(x, y + 1, 12.5));
    g.fillStyle(0x3fbf6a, 1); leaves.forEach(([x, y]) => g.fillCircle(x, y, 11.5));
    g.fillStyle(0x6fdc8f, 1); leaves.forEach(([x, y]) => g.fillCircle(x - 3, y - 3, 4));
    g.fillStyle(0xffffff, 1); g.fillCircle(32, 32, 7.5);  // the commit node
    g.fillStyle(0x2a8a4b, 1); g.fillCircle(32, 32, 3.5);
    g.generateTexture('mat_lucky', 64, 64);
    g.destroy();
  }

  function duck(scene) {
    const g = scene.make.graphics({ x: 0, y: 0 }, false);
    g.fillStyle(0xe0a300, 1); g.fillPoints(ellipsePoints(62, 88, 46, 27, 0), true);
    g.fillStyle(0xffd43b, 1); g.fillPoints([{ x: 16, y: 66 }, { x: 28, y: 46 }, { x: 42, y: 74 }], true);
    g.fillStyle(0xffd43b, 1); g.fillPoints(ellipsePoints(62, 82, 45, 23, 0), true);
    g.fillStyle(0xf2b705, 1); g.fillPoints(ellipsePoints(56, 84, 22, 11, -0.25), true);
    g.fillStyle(0xe0a300, 1); g.fillCircle(87, 49, 24);
    g.fillStyle(0xffd43b, 1); g.fillCircle(86, 46, 24);
    g.fillStyle(0xffe680, 1); g.fillCircle(78, 38, 8);
    g.fillStyle(0xe56f00, 1); g.fillPoints(ellipsePoints(108, 58, 12, 5, 0.1), true);
    g.fillStyle(0xff8c1a, 1); g.fillPoints(ellipsePoints(110, 53, 14, 6, -0.05), true);
    g.fillStyle(0x1f1f1f, 1); g.fillCircle(93, 40, 4.5);
    g.fillStyle(0xffffff, 1); g.fillCircle(94.5, 38.5, 1.6);
    g.generateTexture('mat_duck', 128, 128);
    g.destroy();
  }

  function band(scene) {
    const t = scene.textures.createCanvas('band', 128, 512);
    const ctx = t.getContext();
    const grad = ctx.createLinearGradient(0, 0, 128, 0);
    grad.addColorStop(0, 'rgba(255,255,255,0)');
    grad.addColorStop(0.42, 'rgba(255,255,255,0.85)');
    grad.addColorStop(0.5, 'rgba(255,255,255,1)');
    grad.addColorStop(0.58, 'rgba(255,255,255,0.85)');
    grad.addColorStop(1, 'rgba(255,255,255,0)');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, 128, 512);
    t.refresh();
  }

  function vignette(scene) {
    const t = scene.textures.createCanvas('vignette', 512, 512);
    const ctx = t.getContext();
    const grad = ctx.createRadialGradient(256, 230, 60, 256, 256, 330);
    grad.addColorStop(0, 'rgba(0,0,0,0)');
    grad.addColorStop(0.55, 'rgba(0,0,0,0.55)');
    grad.addColorStop(1, 'rgba(0,0,0,1)');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, 512, 512);
    t.refresh();
  }

  return {
    make(scene) { keyboard(scene); beans(scene); lucky(scene); duck(scene); band(scene); vignette(scene); },
  };
})();
