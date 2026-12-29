(() => {
const lane = document.getElementById('lane'), msg = document.getElementById('msg');
const cars = Array.from({length: 10}, (_, i) => {
  const el = document.createElement('div');
  el.textContent = i + 1;
  el.style.cssText = 'position:absolute;top:10px;width:22px;text-align:center;border-radius:4px;color:#000';
  lane.appendChild(el);
  return {el, pos: 900 - i * 100, v: 60};
});
let brakeTicks = 0;
document.getElementById('brake').onclick = () => brakeTicks = 40;
setInterval(() => {
  const gaps = cars.map((c, i) => (cars[(i + 9) % 10].pos - c.pos + 1000) % 1000);
  cars.forEach((c, i) => {
    const target = i === 2 && brakeTicks > 0 ? 0 : Math.max(0, Math.min(60, (gaps[i] - 30) * 1.2));
    c.v += Math.max(-8, Math.min(2, target - c.v));
  });
  cars.forEach(c => {
    c.pos = (c.pos + c.v * 0.05) % 1000;
    c.el.style.left = (c.pos / 1000 * 95) + '%';
    c.el.style.background = c.v < 30 ? '#ef7398' : '#3cc4b4';
  });
  brakeTicks = Math.max(0, brakeTicks - 1);
  const slow = cars.map((c, i) => i).filter(i => cars[i].v < 30);
  const front = slow.find(i => gaps[i] > 60 && !(i === 2 && brakeTicks > 0));
  msg.textContent = front !== undefined ? `Car ${front + 1}: road ahead is clear, move off smoothly.`
    : slow.length ? 'Slowdown: cars behind, slow early and keep your gap.' : 'Traffic is flowing.';
}, 100);
})();
