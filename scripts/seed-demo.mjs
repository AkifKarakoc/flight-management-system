#!/usr/bin/env node
/**
 * Seeds demo routes and flights (today and the coming days) through the public APIs (Turkey-focused).
 *
 * Reference data (airports, airlines, aircraft) is created by the Liquibase changeset
 * 007-seed-demo-reference-data, so start reference-service first. This script needs both
 * services running. Flight dates are relative to today, which is why they are created
 * here and not in a migration (the API rejects flights in the past).
 *
 *   node scripts/seed-demo.mjs
 *
 * Optional environment variables:
 *   REFERENCE_URL (default http://localhost:8081)   FLIGHT_URL (default http://localhost:8082)
 *   SUPERADMIN_PASSWORD (falls back to ./.env)      DAYS (default 7)
 *
 * Safe to run more than once: existing routes and flights are skipped.
 * Requires Node.js 18+ (global fetch).
 */
import { existsSync, readFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const REFERENCE_URL = process.env.REFERENCE_URL ?? 'http://localhost:8081'
const FLIGHT_URL = process.env.FLIGHT_URL ?? 'http://localhost:8082'
const DAYS = Number(process.env.DAYS ?? 7)

function readPasswordFromDotEnv() {
  const file = join(dirname(fileURLToPath(import.meta.url)), '..', '.env')
  if (!existsSync(file)) return undefined
  const line = readFileSync(file, 'utf8').split(/\r?\n/).find(l => l.startsWith('SUPERADMIN_PASSWORD='))
  return line?.slice('SUPERADMIN_PASSWORD='.length).trim()
}

const PASSWORD = process.env.SUPERADMIN_PASSWORD ?? readPasswordFromDotEnv()
if (!PASSWORD) {
  console.error('SUPERADMIN_PASSWORD is not set and no .env file was found.')
  process.exit(1)
}

// Aircraft registrations created by the seed migration, per airline IATA code
const FLEET = {
  TK: ['TC-D01', 'TC-D02', 'TC-D03', 'TC-D04', 'TC-D05'],
  PC: ['TC-D11', 'TC-D12', 'TC-D13'],
  XQ: ['TC-D21', 'TC-D22'],
  VF: ['TC-D31', 'TC-D32'],
  XC: ['TC-D41'],
  LH: ['D-DM01'],
  BA: ['G-DM01'],
  AF: ['F-DM01'],
  EK: ['A6-DM01'],
}

// name, origin, destination, via airports, block time in minutes, operating airlines
const ROUTES = [
  ['İstanbul - Ankara', 'IST', 'ESB', [], 65, ['TK', 'VF']],
  ['İstanbul - İzmir', 'IST', 'ADB', [], 70, ['TK', 'PC', 'VF']],
  ['İstanbul - Antalya', 'IST', 'AYT', [], 85, ['TK', 'PC', 'XQ']],
  ['İstanbul - Trabzon', 'IST', 'TZX', [], 105, ['TK', 'PC']],
  ['İstanbul - Dalaman', 'IST', 'DLM', [], 80, ['TK', 'XC']],
  ['İstanbul - Bodrum', 'IST', 'BJV', [], 75, ['TK', 'PC']],
  ['İstanbul - Gaziantep', 'IST', 'GZT', [], 115, ['TK', 'VF']],
  ['İstanbul - Diyarbakır', 'IST', 'DIY', [], 120, ['TK', 'PC']],
  ['Sabiha Gökçen - Ankara', 'SAW', 'ESB', [], 65, ['PC', 'VF']],
  ['Sabiha Gökçen - İzmir', 'SAW', 'ADB', [], 70, ['PC']],
  ['Sabiha Gökçen - Antalya', 'SAW', 'AYT', [], 85, ['PC', 'XQ']],
  ['Ankara - İzmir', 'ESB', 'ADB', [], 75, ['TK', 'PC', 'VF']],
  ['Ankara - Antalya', 'ESB', 'AYT', [], 70, ['TK', 'XQ']],
  ['Adana - İstanbul', 'ADA', 'IST', [], 100, ['TK', 'PC']],
  ['Kayseri - İstanbul', 'ASR', 'IST', [], 90, ['TK', 'PC']],
  ['Samsun - İstanbul', 'SZF', 'IST', [], 90, ['TK']],
  ['Erzurum - Ankara', 'ERZ', 'ESB', [], 105, ['TK']],
  ['Van - Ankara', 'VAN', 'ESB', [], 125, ['TK', 'PC']],
  ['İstanbul - Van (Ankara aktarmalı)', 'IST', 'VAN', ['ESB'], 240, ['TK']],
  ['İzmir - Trabzon (Ankara aktarmalı)', 'ADB', 'TZX', ['ESB'], 230, ['TK']],
  ['İstanbul - Frankfurt', 'IST', 'FRA', [], 200, ['TK', 'LH']],
  ['İstanbul - Londra', 'IST', 'LHR', [], 230, ['TK', 'BA']],
  ['İstanbul - Paris', 'IST', 'CDG', [], 225, ['TK', 'AF']],
  ['İstanbul - Amsterdam', 'IST', 'AMS', [], 215, ['TK', 'PC']],
  ['İstanbul - Dubai', 'IST', 'DXB', [], 250, ['TK', 'EK']],
  ['İstanbul - New York', 'IST', 'JFK', [], 650, ['TK']],
  ['Antalya - Frankfurt', 'AYT', 'FRA', [], 220, ['XQ', 'LH']],
]

let token = ''

async function call(base, path, { method = 'GET', body } = {}) {
  const res = await fetch(`${base}/api/v1${path}`, {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
    body: body ? JSON.stringify(body) : undefined,
  })
  const text = await res.text()
  const data = text ? JSON.parse(text) : null
  if (!res.ok) {
    const error = new Error(data?.message ?? `${method} ${path} -> ${res.status}`)
    error.status = res.status
    throw error
  }
  return data
}

const pad = n => String(n).padStart(2, '0')
const isoLocal = d =>
  `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:00`
const isoDate = d => isoLocal(d).slice(0, 10)

async function main() {
  const login = await call(REFERENCE_URL, '/auth/login', {
    method: 'POST',
    body: { username: 'superadmin', password: PASSWORD },
  })
  token = login.accessToken
  console.log('Logged in as superadmin')

  // Resolve airline and aircraft IDs (created by the seed migration)
  const airlineIds = {}
  const aircraftIds = {}
  for (const [iata, regs] of Object.entries(FLEET)) {
    try {
      airlineIds[iata] = (await call(REFERENCE_URL, `/airlines/iata/${iata}`)).id
    } catch {
      console.warn(`Airline ${iata} not found - was reference-service restarted so the seed migration ran?`)
      continue
    }
    aircraftIds[iata] = []
    for (const reg of regs) {
      try {
        aircraftIds[iata].push((await call(REFERENCE_URL, `/aircraft/registration/${reg}`)).id)
      } catch {
        console.warn(`Aircraft ${reg} not found`)
      }
    }
  }

  // Routes: reuse existing ones by name, create the missing ones
  const existing = await call(FLIGHT_URL, '/routes?size=500')
  const pathKey = (origin, destination, via) => [origin, ...via, destination].join('>')
  const existingByPath = new Map(
    existing.content.map(r => [
      pathKey(r.originAirport?.iata, r.destinationAirport?.iata, (r.viaAirports ?? []).map(a => a.iata)),
      r.id,
    ]),
  )
  const routeIds = new Map(existing.content.map(r => [r.name, r.id]))
  let routesCreated = 0
  for (const [name, origin, destination, via, minutes] of ROUTES) {
    if (routeIds.has(name)) continue
    // The API allows one route per airport path, so reuse a differently named one
    const sameAirports = existingByPath.get(pathKey(origin, destination, via))
    if (sameAirports) {
      routeIds.set(name, sameAirports)
      continue
    }
    try {
      const route = await call(FLIGHT_URL, '/routes', {
        method: 'POST',
        body: {
          name,
          description: `${origin} → ${[...via, destination].join(' → ')}`,
          originAirportIata: origin,
          destinationAirportIata: destination,
          viaAirportIatas: via,
          isDirectFlight: via.length === 0,
          estimatedDuration: minutes,
          active: true,
        },
      })
      routeIds.set(name, route.id)
      routesCreated++
    } catch (e) {
      console.warn(`Route "${name}" skipped: ${e.message}`)
    }
  }
  console.log(`Routes: ${routesCreated} created, ${new Set(routeIds.values()).size} available`)

  // Flights for today and the next DAYS days: two departures per route per day.
  // Today's flights get a status that matches the current time so the dashboard is not empty.
  let created = 0
  let skipped = 0
  let failed = 0
  let sequence = 0
  const now = new Date()
  const today = new Date(now)
  today.setHours(0, 0, 0, 0)

  for (let day = 0; day <= DAYS; day++) {
    for (const [routeIndex, [name, , , , minutes, airlines]] of ROUTES.entries()) {
      const routeId = routeIds.get(name)
      if (!routeId) continue

      for (let slot = 0; slot < 2; slot++) {
        const airline = airlines[(slot + day) % airlines.length]
        const fleet = aircraftIds[airline]
        if (!airlineIds[airline] || !fleet?.length) continue

        const departure = new Date(today)
        departure.setDate(today.getDate() + day)
        departure.setHours(7 + slot * 12 + (routeIndex % 5), (routeIndex * 7) % 60)
        const arrival = new Date(departure.getTime() + minutes * 60000)
        const flightNumber = `${airline}${1000 + routeIndex * 10 + slot * 5 + (day % 5)}`
        sequence++

        try {
          const exists = await call(
            FLIGHT_URL,
            `/flights/exists?flightNumber=${flightNumber}&date=${isoDate(departure)}`,
          )
          if (exists === true) {
            skipped++
            continue
          }
          // Today's flights that already left or landed carry a matching status and actual times
          let status = 'SCHEDULED'
          let actualDeparture
          let actualArrival
          if (arrival <= now) {
            status = 'ARRIVED'
            actualDeparture = isoLocal(departure)
            actualArrival = isoLocal(arrival)
          } else if (departure <= now) {
            status = 'EN_ROUTE'
            actualDeparture = isoLocal(departure)
          }

          const flight = await call(FLIGHT_URL, '/flights', {
            method: 'POST',
            body: {
              flightNumber,
              airlineId: airlineIds[airline],
              aircraftId: fleet[(routeIndex + slot + day) % fleet.length],
              routeId,
              scheduledDeparture: isoLocal(departure),
              scheduledArrival: isoLocal(arrival),
              actualDeparture,
              actualArrival,
              status,
            },
          })
          created++

          // A little variety for the demo: some delayed, a few cancelled (only flights still scheduled)
          const variant = sequence % 23 === 0 ? 'CANCELLED' : sequence % 9 === 0 ? 'DELAYED' : null
          if (status === 'SCHEDULED' && variant) {
            await call(FLIGHT_URL, `/flights/${flight.id}/status?status=${variant}`, { method: 'PATCH' })
          }
        } catch (e) {
          failed++
          console.warn(`Flight ${flightNumber} on ${isoDate(departure)} failed: ${e.message}`)
        }
      }
    }
  }
  console.log(`Flights: ${created} created, ${skipped} already existed, ${failed} failed`)
}

main().catch(e => {
  console.error(`Seeding failed: ${e.message}`)
  process.exit(1)
})
