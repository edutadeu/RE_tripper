// Gera app/src/main/assets/radares-br.csv a partir do OpenStreetMap (licença ODbL).
// Uso:  node tools/atualizar-radares.mjs [resposta-overpass.json]
// Sem argumento, baixa os dados atuais. Cada linha: latitude,longitude,limite,sentido
// (limite em km/h; limite ou sentido vazio = não informado).
import { existsSync, readFileSync, writeFileSync } from 'node:fs'

const OUT = new URL('../app/src/main/assets/radares-br.csv', import.meta.url)
const QUERY = '[out:json][timeout:80];area["ISO3166-1"="BR"][admin_level=2]->.b;' +
  'node[highway=speed_camera](area.b);out;'
const POINTS = ['N', 'NNE', 'NE', 'ENE', 'E', 'ESE', 'SE', 'SSE', 'S', 'SSW', 'SW', 'WSW', 'W', 'WNW', 'NW', 'NNW']

function limit(tag) {
  const m = /^\s*(\d{2,3})(\s*km\/h)?\s*$/i.exec(tag ?? '')
  const v = m ? Number(m[1]) : 0
  return v >= 20 && v <= 120 ? String(v) : ''
}

function direction(tag) {
  const t = (tag ?? '').trim().toUpperCase()
  if (/^\d+(\.\d+)?$/.test(t) && Number(t) <= 360) return String(Math.round(Number(t)) % 360)
  const i = POINTS.indexOf(t)
  return i < 0 ? '' : String(Math.round(i * 22.5))
}

async function load() {
  if (process.argv[2]) return JSON.parse(readFileSync(process.argv[2], 'utf8'))
  const r = await fetch('https://overpass-api.de/api/interpreter', {
    method: 'POST',
    headers: { 'User-Agent': 'speed-camera-list' },
    body: new URLSearchParams({ data: QUERY }),
  })
  if (!r.ok) throw new Error(`OpenStreetMap respondeu ${r.status}`)
  return r.json()
}

const json = await load()
// O Overpass devolve lista parcial com um "remark" quando estoura o tempo.
if (json.remark) throw new Error(`Resposta incompleta: ${json.remark}`)
const rows = [...new Set(json.elements.map((e) =>
  [e.lat.toFixed(5), e.lon.toFixed(5), limit(e.tags.maxspeed), direction(e.tags.direction)].join(',')))].sort()

const before = existsSync(OUT) ? readFileSync(OUT, 'utf8').split('\n').filter((l) => l && l[0] !== '#').length : 0
if (rows.length < Math.max(1000, before * 0.8)) {
  throw new Error(`Só ${rows.length} radares (antes: ${before}). Arquivo mantido como estava.`)
}
const date = (json.osm3s?.timestamp_osm_base ?? new Date().toISOString()).slice(0, 10)
writeFileSync(OUT, `# (c) OpenStreetMap contributors, ODbL 1.0, https://www.openstreetmap.org/copyright\n# ${date}\n${rows.join('\n')}\n`)
console.log(`${rows.length} radares (antes: ${before}), dados de ${date}`)
