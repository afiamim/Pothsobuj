const map = L.map('map').setView([23.8103, 90.4125], 8);
L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {attribution: '&copy; OpenStreetMap contributors'}).addTo(map);
document.querySelectorAll('.hz').forEach(e => {
  const text = document.createElement('span'); text.textContent = e.dataset.label;
  L.circleMarker([e.dataset.lat, e.dataset.lng], {color: '#f2994a', radius: 9}).addTo(map).bindPopup(text);
});
const distance = document.querySelector('[name=distance]');
const layer = L.layerGroup().addTo(map);
let points = [];
function draw() {
  layer.clearLayers();
  points.forEach(p => L.marker(p).addTo(layer));
  if (points.length < 2) return;
  const [a, b] = points;
  const fallback = () => {
    L.polyline([a, b], {dashArray: '6'}).addTo(layer);
    distance.value = (map.distance(a, b) * 1.3 / 1000).toFixed(1);
  };
  // OSRM public demo server: fine for a student demo, not for production
  fetch(`https://router.project-osrm.org/route/v1/driving/${a.lng},${a.lat};${b.lng},${b.lat}?overview=full&geometries=geojson`)
    .then(r => r.json()).then(d => {
      const route = d.routes[0];
      L.geoJSON(route.geometry).addTo(layer);
      distance.value = (route.distance / 1000).toFixed(1);
    }).catch(fallback);
}
map.on('click', e => {
  if (distance) {
    points = points.length === 1 ? [points[0], e.latlng] : [e.latlng];
  } else {
    points = [e.latlng];
    document.getElementById('lat').value = e.latlng.lat;
    document.getElementById('lng').value = e.latlng.lng;
  }
  draw();
});
